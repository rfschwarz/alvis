/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import com.dictiography.collections.IndexedNavigableSet;
import com.dictiography.collections.IndexedTreeSet;
import com.general.gui.progress.Progressable;
import com.general.utils.GUIutils;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.GUIConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.font.TextLayout;
import java.awt.geom.CubicCurve2D;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.RenderedImage;
import java.awt.image.SampleModel;
import java.awt.image.WritableRenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Observable;
import java.util.Observer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import org.jaitools.tilecache.DiskCachedTile;
import org.jaitools.tiledimage.DiskMemImage;

/**
 *
 * @author rfs
 */
public class SequenceBundlesRenderer {
	boolean initialised=false;
	private DiskMemImage sequenceImage;
	private DiskMemImage selectedSequenceImage;
	private BufferedImage rowSelectionMarker;
	private BufferedImage colSelectionMarker;
	private BufferedImage selectionCaret;
	BufferedImage selectionMarker;	
	private int[][] yPositions;
	private BufferedImage backgroundImageLegend;
	private BufferedImage backgroundImageHorizontalLines;
	private BufferedImage backgroundImageVerticalLines;
	private final int TEXT_SIZE_COL_NUMBERS=11;
    final int OFFSET_X=10; // space between left edge of drawing area and the legend
    final int OFFSET_Y = 20; // space between top edge of drawing area and the plot
	public final Color DEFAULT_BUNDLE_COLOR=new Color(0,0,80);
	public final Color SELECTED_BUNDLE_COLOR=new Color(255,0,0,255);
	public final Color SELECTION_MARKER_COLOR=new Color(255,165,0,100);
	public final Color SELECTION_CARET_COLOR=new Color(255,165,0,255);
	public final Color LINE_COLOR = new Color(0,0,80,25);
	
    //int baseX = 25; // step size in X direction (effectively X-axis zoom)
    int baseY = 20;//45; // step size in the Y direction (effectively Y-axis zoom)
    int tangL = 20; // curvature of the bundles
    int tangR = 20;
    private int bundleIndent = 50; // start position X of the bundles

    int maxBundleWidth = 15;

    int [] [] Err;

    private int drawingAreaHeight = 300;
    private int drawingAreaWidth = 1000;
    
    private int[][] cumulativeOffset;
	private int cellHeight;

	private final JSequenceBundle view;
	private int cellWidth=15;
	private int alpha=255;
	private int numberOfGroups;
	private BufferedImage backgroundImageColumnHeader;
    private CubicCurve2D[][] curves;
	private static final int COLUMNS_PER_TILE = 5;
	private static final int MAX_NUMBER_OF_THREADS=1;
	private int tileWidth = cellWidth * COLUMNS_PER_TILE;
	ExecutorService threadPool = Executors.newFixedThreadPool(MAX_NUMBER_OF_THREADS);	
			
    public SequenceBundlesRenderer(JSequenceBundle view) {
		this.view=view;
    }

	// BEGIN INITIALIZATION METHODS
	public void init() { // should be called once after the alignment has been set
	    calculateSize();		
		setupArraysAndPositions();
		alpha=Math.min(255, 6000 / (view.alignment.getSequenceCount()+1));
		prerenderSelectionMarker();
		prerenderSelectionCaret();
		prerenderBackgroundHorizontalLines();
		prerenderBackgroundVerticalLines();
		renderAllSequences();
		renderColumnHeaders();
		initialised=true;
	}

	private void calculateSize() {
		cellHeight = maxBundleWidth + 4;
		baseY = maxBundleWidth + 1;
		drawingAreaHeight = 2 * OFFSET_Y + (view.alphabet.size()+1) * cellHeight;
		drawingAreaWidth = columnToXRight(view.alignment.length()-1)+1;
    }

	private void setupArraysAndPositions() {
        cumulativeOffset = new int [view.alignment.getLength()] [view.alphabet.size()+1]; // acount for the GAP char, and for not found characters which will return -1 in the index
        yPositions = new int[view.alignment.getSequenceCount()][view.alignment.getLength()];
		
		IndexedNavigableSet<Integer> groupIndices = new IndexedTreeSet<>(view.sequenceGroups.values());
		int nDefaultGroup = view.alignment.getSequenceCount()-view.sequenceGroups.size();
		if (nDefaultGroup>0){
			groupIndices.add(0);
		}
		numberOfGroups = groupIndices.size();
		
		for (int z = 0; z < view.alignment.getSequenceCount(); z = z + 1) {
			Sequence sequence = view.alignment.getSequence(z);
			Integer group = view.sequenceGroups.get(sequence);
			if (group==null) group=0;
			int groupIndex=groupIndices.entryIndex(group);
			
            for (int ii=0; ii<view.alignment.getLength(); ii++) {
                char position = sequence.getAlignedSequence().charAt(ii);
                int alphabetIndex;
                if (position == view.gapChar) {
                    alphabetIndex = view.alphabet.size();
                } else {
                    alphabetIndex = view.alphabet.indexOf(position);
                }
                yPositions[z][ii] = calculateYPosition(ii, alphabetIndex, groupIndex);
            }
		}		

		// setup bezier curves
		curves = new CubicCurve2D[view.alignment.getSequenceCount()][Math.max(0, view.alignment.getLength()-1)];		
		for (int z = 0; z < view.alignment.getSequenceCount(); z = z + 1) {
			for (int ii=0; ii<view.alignment.getLength()-1; ii++) {
				double xfrom;
				double xto;
				if (ii==0) {
					xfrom = columnToXLeft(ii)+1;
				} else {
					xfrom = columnToXCenter(ii);
				}
				if (ii==view.alignment.getLength()-2) {
					xto = columnToXRight(ii+1)-1;
				} else {
					xto = columnToXCenter(ii+1)-1;
				}
				curves[z][ii]=new CubicCurve2D.Double(xfrom, yPositions[z][ii], xfrom+tangL, yPositions[z][ii], xto-tangR, yPositions[z][ii+1], xto, yPositions[z][ii+1]);
			}
		}		
		
		
	}
	
    private int calculateYPosition(int colIndex, int alphabetIndex, int groupIndex) {
		int groupBundleWidth = maxBundleWidth/numberOfGroups;
        cumulativeOffset[colIndex][alphabetIndex] ++;
//        int y = OFFSET_Y + (cellHeight-maxBundleWidth)/2 + 1 + alphabetIndex * cellHeight + cumulativeOffset[colIndex][alphabetIndex] % maxBundleWidth;        
		int y = OFFSET_Y + (cellHeight-maxBundleWidth)/2 + 1 + alphabetIndex * cellHeight  + groupIndex * groupBundleWidth + cumulativeOffset[colIndex][alphabetIndex] % groupBundleWidth;        
	
        return y;
    }

	private void prerenderSelectionMarker() {
		this.selectionMarker = new BufferedImage(cellWidth, cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = selectionMarker.createGraphics();
		GUIutils.setQualityRenderingHints(g2);
		g2.setColor(SELECTION_MARKER_COLOR);
		g2.fillRect(0, 0, cellWidth, cellHeight);
		g2.dispose();
	}
	
	private void prerenderSelectionCaret() {
		this.selectionCaret = new BufferedImage(cellWidth, cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = selectionCaret.createGraphics();
		GUIutils.setQualityRenderingHints(g2);
		g2.setColor(SELECTION_CARET_COLOR);
		g2.setStroke(new BasicStroke(3));
		g2.drawRect(0, 0, cellWidth-1, cellHeight-1);
		g2.dispose();
	}
	// END INITIALIZATION METHODS

	public void renderAllSequences() {
		int seqCount = view.alignment.getSequenceCount();
		int[] allSequences = new int[seqCount];
		Color[] sequenceColors = new Color[seqCount];
		for (int i=0;i<seqCount;i++){
			allSequences[i]=i;
			Integer group = view.sequenceGroups.get(view.alignment.getSequence(i));
			sequenceColors[i] = GUIConstants.GROUP_COLORS[group];
		}

		ColorModel cm = ColorModel.getRGBdefault();
		SampleModel sm = cm.createCompatibleSampleModel(tileWidth, getDrawingAreaHeight());
		sequenceImage = new DiskMemImage(getDrawingAreaWidth(), getDrawingAreaHeight(), sm, cm);
//		sequenceImage.getTileCache().setDiagnostics(true);
//		sequenceImage.getTileCache().addObserver(new Observer() {
//			@Override
//			public void update(Observable o, Object otile) {
//				DiskCachedTile tile = (DiskCachedTile)otile;
//
//				StringBuffer sb = new StringBuffer();
//				sb.append("Tile at ");
//				sb.append(tile.getLocation());
//				sb.append(" ");
//
//				int actionValue = tile.getAction();
//				sb.append(DiskCachedTile.TileAction.get(actionValue).getDescription());
//
//				System.out.println(sb.toString() + " - " + String.format("%d tiles cached; %d resident in memory", sequenceImage.getTileCache().getNumTiles(), sequenceImage.getTileCache().getNumResidentTiles()));				
//			}
//		});
//		Graphics2D g = sequenceImage.createGraphics();
//		GUIutils.setQualityRenderingHints(g);
		drawSequencesInBackground(sequenceImage,allSequences, sequenceColors, true);
	}

	private void renderColumnHeaders() {
		BufferedImage img = new BufferedImage(getDrawingAreaWidth(), 50, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		g.setColor(DEFAULT_BUNDLE_COLOR);
        for (int i=0;i<view.alignment.length();i++) {
			int xposchar = columnToXCenter(i);
			String text = Integer.toString(i+1);
			TextLayout layout = new TextLayout(text, g.getFont(), g.getFontRenderContext());
			g.drawString(text, xposchar - (int)layout.getBounds().getWidth()/2, OFFSET_Y-5);
        }
		g.dispose();
		this.backgroundImageColumnHeader=img;
	}
	
	
	public void renderSelectedSequences(int[] selectionIndices) {
		ColorModel cm = ColorModel.getRGBdefault();
		SampleModel sm = cm.createCompatibleSampleModel(tileWidth, getDrawingAreaHeight());
		selectedSequenceImage = new DiskMemImage(getDrawingAreaWidth(), getDrawingAreaHeight(), sm, cm);
		drawSequencesInBackground(selectedSequenceImage,selectionIndices, new Color[]{SELECTED_BUNDLE_COLOR}, false);
	}
	
	public BufferedImage getRowSelectionMarker(int row) {
		return rowSelectionMarker;
	}
	
	public BufferedImage getColSelectionMarker(int col) {
		return colSelectionMarker;
	}
	
	private void prerenderBackgroundHorizontalLines() {
		int width = 50;
		BufferedImage img = new BufferedImage(width, getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		
		// begin draw legend and horizontal lines
        g.setColor(LINE_COLOR);
		
		g.drawLine(0, rowToYTop(0), width, rowToYTop(0));
        for (int i=0; i<=view.alphabet.size(); i++) {
			g.drawLine(0, rowToYTop(i+1), width, rowToYTop(i+1));
		}
        // end draw legend
		g.dispose();
		this.backgroundImageHorizontalLines=img;
		
	}
	
	private void prerenderBackgroundVerticalLines() {
		BufferedImage img = new BufferedImage(getCellWidth(), getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);

        // begin draw vertical divider lines
		g.setColor(LINE_COLOR);
		Font f = new Font(g.getFont().getName(), g.getFont().getStyle(), TEXT_SIZE_COL_NUMBERS);
		g.setFont(f);

        int xpos = columnToXLeft(0); //getBundleIndent()-getAlignmentPanel().getSplitPane().getDividerSize()/2;
        g.drawLine(xpos, OFFSET_Y, xpos, rowToYTop(view.alphabet.size()+1));
		g.dispose();
		this.backgroundImageVerticalLines=img;
	}
	
	void drawSequences(Graphics2D g, int[] sequenceIndices, Color[] colors, boolean adjustAlpha) {	
		int[] columnIndices = GeneralUtils.range(0, view.alignment.getLength()-1);
		drawBundleSegments(g, sequenceIndices, columnIndices, colors, adjustAlpha);
		g.dispose();
    }

	void drawSequencesInBackground(final DiskMemImage img, final int[] sequenceIndices, final Color[] colors, final boolean adjustAlpha) {	
		int numberOfTiles = (int)Math.ceil(((double)view.alignment.getLength()-1)/COLUMNS_PER_TILE);
		view.progressModel.setMinimum(0);
		view.progressModel.setMaximum(numberOfTiles);
		view.progressModel.setValue(0);
		view.progressModel.setIndeterminate(false);
		view.progressModel.setStatusText("Rendering...");
		view.progressModel.setState(Progressable.STATE_RUNNING);
		for (int i=0;i<numberOfTiles;i++) {
			final int[] columnIndices = GeneralUtils.range(i*COLUMNS_PER_TILE, Math.min((i+1)*COLUMNS_PER_TILE, view.alignment.getLength()-1));

	        threadPool.submit(new Runnable() {
				Graphics2D g;
				@Override
				public void run() {
					g = img.createGraphics();
					GUIutils.setQualityRenderingHints(g);
					drawBundleSegments(g, sequenceIndices, columnIndices, colors, adjustAlpha);
					g.dispose();
					SwingUtilities.invokeLater(new Runnable(){
						@Override
						public void run() {
							view.repaint();
							view.progressModel.setValue(view.progressModel.getValue()+1);
							if (view.progressModel.getValue()==view.progressModel.getMaximum()) {
								view.progressModel.setState(Progressable.STATE_IDLE);								
							}
						}
					});
				}
			 });
		}
    }

	void drawBundleSegments(Graphics2D g, int[] sequenceIndices, int[] segmentIndices, Color[] colors, boolean adjustAlpha) {	
        for (int y:segmentIndices) {		
			for (int i=0;i<sequenceIndices.length;i++) {
				int z=sequenceIndices[i];
				Color color = colors[i % colors.length]; // recycle if necessary
				if (!adjustAlpha) {
					g.setColor(color);
				} else {
					g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), this.alpha));
				}
                g.draw(curves[z][y]);
            }
        }
		g.dispose();
    }
	
	public int rowToYTop(int row) {
		return OFFSET_Y + row*cellHeight;
	} 
	
    protected int columnToXCenter(int column) {
        int x;
        x = (columnToXLeft(column)+columnToXRight(column))/2;            
        return x;
    }
    
    protected int columnToXLeft(int column) {
        int x;
		x = column * cellWidth + (cellWidth-2)/2;
        return x;
    }
    
    protected int columnToXRight(int column) {
		return columnToXLeft(column+1);
	}

	public static byte[] imageToByteArray(RenderedImage img) {
		ByteArrayOutputStream bos = new ByteArrayOutputStream();
		try {
			ImageIO.write(img, "png", bos);
		} catch (IOException ex) {
			Logger.getLogger(SequenceBundlesRenderer.class.getName()).log(Level.SEVERE, null, ex);
		}
		return bos.toByteArray();
	}
	
	public static BufferedImage byteArrayToImage(byte[] buf) {
		ByteArrayInputStream bis = new ByteArrayInputStream(buf);
		BufferedImage img=null;
		
		try {
			img = ImageIO.read(bis);
		} catch (IOException ex) {
			Logger.getLogger(SequenceBundlesRenderer.class.getName()).log(Level.SEVERE, null, ex);
		}
		return img;
	}
	
    public void setDrawingAreaHeight(int height) {
        this.drawingAreaHeight = height;
    }
    
    /**
     * @return the offsetX
     */
    public int getBundleIndent() {
        return bundleIndent;
    }

    /**
     * @param offsetX the offsetX to set
     */
    public void setBundleIndent(int offsetX) {
        this.bundleIndent = offsetX;
    }

	/**
	 * @return the yPositions
	 */
	public int[][] getYPositions() {
		return yPositions;
	}

	/**
	 * @return the selectedSequenceImage
	 */
	public DiskMemImage getSelectedSequenceImage() {
		return selectedSequenceImage;
	}

	/**
	 * @return the selectionCaret
	 */
	public BufferedImage getSelectionCaret() {
		return selectionCaret;
	}

	/**
	 * @return the backgroundImageLegendHorizontalLines
	 */
	public BufferedImage getBackgroundImageHorizontalLines() {
		return backgroundImageHorizontalLines;
	}

	/**
	 * @return the backgroundImageVerticalLines
	 */
	public BufferedImage getBackgroundImageVerticalLines() {
		return backgroundImageVerticalLines;
	}

	/**
	 * @return the backgroundImageLegend
	 */
	public BufferedImage getBackgroundImageLegend() {
		return backgroundImageLegend;
	}

	/**
	 * @return the drawingAreaHeight
	 */
	public int getDrawingAreaHeight() {
		return drawingAreaHeight;
	}

	/**
	 * @return the drawingAreaWidth
	 */
	public int getDrawingAreaWidth() {
		return drawingAreaWidth;
	}
	/**
	 * @return the sequenceImages
	 */
	public DiskMemImage getSequenceImage() {
		return this.sequenceImage;
	}

	/**
	 * @return the cellWidth
	 */
	public int getCellWidth() {
		return cellWidth;
	}

	/**
	 * @param cellWidth the cellWidth to set
	 */
	public void setCellWidth(int cellWidth) {
		this.cellWidth = cellWidth;
		this.tileWidth = cellWidth * COLUMNS_PER_TILE;
	}

	/**
	 * @return the backgroundImageColumnHeader
	 */
	public BufferedImage getBackgroundImageColumnHeader() {
		return backgroundImageColumnHeader;
	}

	/**
	 * @return the cellHeight
	 */
	public int getCellHeight() {
		return cellHeight;
	}

	/**
	 * @param cellHeight the cellHeight to set
	 */
	public void setCellHeight(int cellHeight) {
		this.cellHeight = cellHeight;
	}

	/**
	 * @return the selectionMarker
	 */
	public BufferedImage getSelectionMarker() {
		return selectionMarker;
	}

	/**
	 * @return the initialised
	 */
	public boolean isInitialised() {
		return initialised;
	}


}
