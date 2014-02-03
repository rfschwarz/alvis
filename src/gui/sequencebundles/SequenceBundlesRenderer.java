/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import com.dictiography.collections.IndexedNavigableSet;
import com.dictiography.collections.IndexedTreeSet;
import com.general.utils.GUIutils;
import gui.sequencebundles.event.GridPoint;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.GUIConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.font.TextLayout;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import processing.core.PApplet;
import static processing.core.PApplet.min;
import processing.core.PGraphics;
import processing.data.StringList;

/**
 *
 * @author rfs
 */
public class SequenceBundlesRenderer {
	private Image sequenceImage;
	private Image selectedSequenceImage;
	private BufferedImage rowSelectionMarker;
	private BufferedImage colSelectionMarker;
	private BufferedImage selectionCaret;
	
	private int[][] yPositions;
	private BufferedImage backgroundImageLegend;
	private BufferedImage backgroundImageHorizontalLines;
	private BufferedImage backgroundImageVerticalLines;
	private final int TEXT_SIZE_COL_NUMBERS=11;
    final int OFFSET_X=10; // space between left edge of drawing area and the legend
    private final int OFFSET_Y = 20; // space between top edge of drawing area and the plot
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

    StringList inventory;
    int [] [] Err;

    private int drawingAreaHeight = 300;
    private int drawingAreaWidth = 1000;
    
	private PGraphics primaryGraphics;
	private final PAppletHack papplet = new PAppletHack();
    private int[][] cumulativeOffset;
	private int cellHeight;

	private BufferedImage selectionMarker;
	private BufferedImage selectionMarkerLayer;
	private final SequenceBundlesPanel panel;
	private int cellWidth=15;
	private int alpha=255;
	private int numberOfGroups;
	private BufferedImage backgroundImageColumnHeader;
    
    public SequenceBundlesRenderer(SequenceBundlesPanel panel) {
		this.panel=panel;
    }

	private PGraphics createProcessingGraphics() {
		PGraphics g = papplet.createGraphics(getDrawingAreaWidth(), getDrawingAreaHeight(), PApplet.JAVA2D);
		return g;
	}

	// BEGIN INITIALIZATION METHODS
	public void init() { // should be called once after the alignment has been set
	    calculateSize();		
		setupArraysAndPositions();
		if (primaryGraphics==null) { // draw for the first time
			PGraphics gp = papplet.createPrimaryGraphics(getDrawingAreaWidth(), getDrawingAreaHeight(), PApplet.JAVA2D);
			papplet.g = gp;
			papplet.noLoop();
		}
		alpha=min(255, 6000 / panel.alignment.getSequenceCount());
		prerenderSelectionMarkers();
		prerenderSelectionCaret();

	}

	private void calculateSize() {
		cellHeight = maxBundleWidth + 4;
		baseY = maxBundleWidth + 1;
		drawingAreaHeight = 2 * OFFSET_Y + (panel.alphabet.size()+1) * cellHeight;
		drawingAreaWidth = columnToXRight(panel.alignment.length()-1)+1;
    }

	private void setupArraysAndPositions() {
        cumulativeOffset = new int [panel.alignment.getLength()] [panel.alphabet.size()+1]; // acount for the GAP char, and for not found characters which will return -1 in the index
        yPositions = new int[panel.alignment.getSequenceCount()][panel.alignment.getLength()];
        
		IndexedNavigableSet<Integer> groupIndices = new IndexedTreeSet<>(panel.sequenceGroups.values());
		int nDefaultGroup = panel.alignment.getSequenceCount()-panel.sequenceGroups.size();
		if (nDefaultGroup>0){
			groupIndices.add(0);
		}
		numberOfGroups = groupIndices.size();
		
		for (int z = 0; z < panel.alignment.getSequenceCount(); z = z + 1) {
			Sequence sequence = panel.alignment.getSequence(z);
			Integer group = panel.sequenceGroups.get(sequence);
			if (group==null) group=0;
			int groupIndex=groupIndices.entryIndex(group);
			
            for (int ii=0; ii<panel.alignment.getLength(); ii++) {
                char position = sequence.getAlignedSequence().charAt(ii);
                int alphabetIndex;
                if (position == panel.gapChar) {
                    alphabetIndex = panel.alphabet.size();
                } else {
                    alphabetIndex = panel.alphabet.indexOf(position);
                }
                yPositions[z][ii] = calculateYPosition(ii, alphabetIndex, groupIndex);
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

	private void prerenderSelectionMarkers() {
		this.selectionMarker = new BufferedImage(cellWidth(), cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = selectionMarker.createGraphics();
		GUIutils.setQualityRenderingHints(g2);
		g2.setColor(SELECTION_MARKER_COLOR);
		g2.fillRect(0, 0, cellWidth(), cellHeight);
		g2.dispose();
	}
	
	private void prerenderSelectionCaret() {
		this.selectionCaret = new BufferedImage(cellWidth(), cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2 = selectionCaret.createGraphics();
		GUIutils.setQualityRenderingHints(g2);
		g2.setColor(SELECTION_CARET_COLOR);
		g2.setStroke(new BasicStroke(3));
		g2.drawRect(0, 0, cellWidth()-1, cellHeight-1);
		g2.dispose();
	}
	// END INITIALIZATION METHODS

	public void renderBackground () {
		backgroundImageLegend = drawBackgroundLegend();
		backgroundImageHorizontalLines = drawBackgroundHorizontalLines();
		backgroundImageVerticalLines = drawBackgroundVerticalLines();
		backgroundImageColumnHeader = drawBackgroundColumnHeader();
	}
	
	public void renderAllSequences() {
		int seqCount = panel.alignment.getSequenceCount();
		int[] allSequences = new int[seqCount];
		Color[] sequenceColors = new Color[seqCount];
		for (int i=0;i<seqCount;i++){
			allSequences[i]=i;
			Integer group = panel.sequenceGroups.get(panel.alignment.getSequence(i));
			sequenceColors[i] = GUIConstants.GROUP_COLORS[group];
		}
		sequenceImage = drawSequences(allSequences, sequenceColors, true);
	}
	
	public void renderSelectedSequences(int[] selectionIndices) {
		selectedSequenceImage = drawSequences(selectionIndices, new Color[]{SELECTED_BUNDLE_COLOR}, false);		
	}
	
	public void renderSelectionMarkers(Iterable<GridPoint> selectedCells) {
		if (!selectedCells.iterator().hasNext()) {
			this.selectionMarkerLayer=null;
		}
		
		this.selectionMarkerLayer = new BufferedImage(drawingAreaWidth, drawingAreaHeight, BufferedImage.TYPE_INT_ARGB);			
		Graphics2D g2 = selectionMarkerLayer.createGraphics();
		GUIutils.setQualityRenderingHints(g2);
		for (GridPoint gp:selectedCells) {
			g2.drawImage(this.selectionMarker, columnToXLeft(gp.x), rowToYTop(gp.y),null);
		}
		g2.dispose();
	}
	
	public BufferedImage getRowSelectionMarker(int row) {
		return rowSelectionMarker;
	}
	
	public BufferedImage getColSelectionMarker(int col) {
		return colSelectionMarker;
	}
	
	private BufferedImage drawBackgroundHorizontalLines() {
		int width = 50;
		BufferedImage img = new BufferedImage(width, getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, width, getDrawingAreaHeight());

		// begin draw legend and horizontal lines
        g.setColor(LINE_COLOR);
		
		g.drawLine(0, rowToYTop(0), columnToXRight(panel.alignment.length()-1), rowToYTop(0));
        for (int i=0; i<=panel.alphabet.size(); i++) {
			g.drawLine(0, rowToYTop(i+1), columnToXRight(panel.alignment.length()-1), rowToYTop(i+1));
		}
        // end draw legend
		g.dispose();
		return img;
		
	}
	
	private BufferedImage drawBackgroundLegend() {
		PGraphics g = createProcessingGraphics();		
		BufferedImage legend = panel.legendRenderer.renderLegend(g, cellHeight, OFFSET_Y);
		return legend;
	}
	
	private BufferedImage drawBackgroundVerticalLines() {
		BufferedImage img = new BufferedImage(getCellWidth(), getDrawingAreaHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);

        // begin draw vertical divider lines
		g.setColor(LINE_COLOR);
		
		Font f = new Font(g.getFont().getName(), g.getFont().getStyle(), TEXT_SIZE_COL_NUMBERS);
		g.setFont(f);

        int xpos = columnToXLeft(0); //getBundleIndent()-getAlignmentPanel().getSplitPane().getDividerSize()/2;
        g.drawLine(xpos, OFFSET_Y, xpos, rowToYTop(panel.alphabet.size()+1));
        for (int i=0;i<panel.alignment.length();i++) {
            xpos = columnToXLeft(i+1);
            g.drawLine(xpos, OFFSET_Y, xpos, rowToYTop(panel.alphabet.size()+1));
        }
		g.dispose();
		return img;
	}
	
	private BufferedImage drawBackgroundColumnHeader() {
		BufferedImage img = new BufferedImage(getDrawingAreaWidth(), 50, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		g.setColor(DEFAULT_BUNDLE_COLOR);
        for (int i=0;i<panel.alignment.length();i++) {
			int xposchar = columnToXCenter(i);
			String text = Integer.toString(i+1);
			TextLayout layout = new TextLayout(text, g.getFont(), g.getFontRenderContext());
			g.drawString(text, xposchar - (int)layout.getBounds().getWidth()/2, OFFSET_Y-5);
        }
		g.dispose();
		return img;
	}
	
	private Image drawSequences(int[] sequenceIndices, Color[] colors, boolean adjustAlpha) {
		PGraphics g = createProcessingGraphics();		
		g.beginDraw();
		g.background (0, 0, 0,0);
        g.smooth();
		g.noFill();
		
        for (int i=0;i<sequenceIndices.length;i++) {
			int z=sequenceIndices[i];
			Color color = colors[i % colors.length]; // recycle if necessary
            g.beginShape();
			g.stroke(color.getRed(),color.getGreen(),color.getBlue(),adjustAlpha?this.alpha:color.getAlpha());
			g.vertex(columnToXLeft(0), yPositions[z][0]);
            for (int y = 1; y < panel.alignment.getLength()-1; y++) {
                g.bezierVertex (columnToXCenter(y-1)+tangL,  yPositions[z][y-1], columnToXCenter(y)-tangR,  yPositions[z][y], columnToXCenter(y),  yPositions[z][y]);
            }
			int y = panel.alignment.getLength()-1; // last vertex
			g.bezierVertex (columnToXCenter(y-1)+tangL,  yPositions[z][y-1], columnToXRight(y)-tangR,  yPositions[z][y], columnToXRight(y),  yPositions[z][y]);
			g.endShape();
        }
		g.endDraw();
        return (Image) g.get().getNative();        
    }

	public int rowToYTop(int row) {
		return OFFSET_Y + row*cellHeight;
	} 
	
	int cellWidth() {
		//return view.getAlignmentPanel().getAlignmentView().getCharBoxSize()+2;
		return this.cellWidth;
	}
   
    protected int columnToXCenter(int column) {
        int x;
        x = (columnToXLeft(column)+columnToXRight(column))/2;            
        return x;
    }
    
    protected int columnToXLeft(int column) {
        int x;
		x = column * cellWidth() + (cellWidth()-2)/2;
        return x;
    }
    
    protected int columnToXRight(int column) {
		return columnToXLeft(column+1);
	}

	protected GridPoint pixelToGrid(Point p) {
		int xTranslated = p.x;
		int yTranslated = p.y - OFFSET_Y;
		int column;
		int row;
		
		if (xTranslated<(cellWidth()/2)) {
			column=GridPoint.HEADER;
		} else if (p.x>columnToXRight(panel.alignment.getLength()-1)) {
			column=GridPoint.OUT_OF_RANGE;
		} else {
			int tmp = xTranslated - ((cellWidth()-2) / 2);
			column = (int) Math.floor(tmp / cellWidth());
		}
		
		if (yTranslated<0) {
			row = GridPoint.HEADER;
		} else if (yTranslated>(panel.alphabet.size()+1)*cellHeight) {
			row = GridPoint.OUT_OF_RANGE;
		} else {
			row = (int)Math.floor((yTranslated)/cellHeight);
		}
		return new GridPoint(column, row);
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
	public Image getSelectedSequenceImage() {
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
	public Image getSequenceImage() {
		return this.sequenceImage;
	}

	/**
	 * @return the selectionMarkerLayer
	 */
	public BufferedImage getSelectionMarkerLayer() {
		return selectionMarkerLayer;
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
	}

	/**
	 * @return the backgroundImageColumnHeader
	 */
	public BufferedImage getBackgroundImageColumnHeader() {
		return backgroundImageColumnHeader;
	}


    class PAppletHack extends PApplet {
        
        public PGraphics createPrimaryGraphics(int w, int h, String renderer) {
            return makeGraphics(w,h,renderer,null,true);
            
        }
    }
    
}
