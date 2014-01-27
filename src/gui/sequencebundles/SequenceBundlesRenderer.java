/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import gui.sequencebundles.event.GridPoint;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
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
    private final int OFFSET_X=10; // space between left edge of drawing area and the legend
    private final int OFFSET_Y = 20; // space between top edge of drawing area and the plot
	public final Color DEFAULT_BUNDLE_COLOR=new Color(0,0,80);
	public final Color SELECTED_BUNDLE_COLOR=new Color(255,0,0,255);
	public final Color SELECTION_MARKER_COLOR=new Color(255,165,0,100);
	public final Color SELECTION_CARET_COLOR=new Color(255,165,0,255);
	private Color bundleColor;
	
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
    
    private PGraphics g;
	private PGraphics primaryGraphics;
	private PAppletHack papplet = new PAppletHack();
    private int[][] cumulativeOffset;
    private final char gapChar;
	private int cellHeight;

	private AbstractLegendRenderer legendRenderer;
	private int cellWidth;
	private MultipleAlignment alignment;
	private SequenceAlphabet alphabet;
	private BufferedImage selectionMarker;
	private BufferedImage selectionMarkerLayer;
    
    public SequenceBundlesRenderer(MultipleAlignment alignment, int cellWidth, char gapChar, AbstractLegendRenderer legendRenderer) {
        this.alignment = alignment;
		this.cellWidth = cellWidth;
        this.gapChar=gapChar;
		this.legendRenderer=legendRenderer;
    }


	private PGraphics createProcessingGraphics() {
		PGraphics g = papplet.createGraphics(getDrawingAreaWidth(), getDrawingAreaHeight(), PApplet.JAVA2D);
		return g;
	}

	private void initializeArrays() {
        cumulativeOffset = new int [alignment.getLength()] [alphabet.size()+1]; // acount for the GAP char, and for not found characters which will return -1 in the index
        yPositions = new int[alignment.getSequenceCount()][alignment.getLength()];
        
        for (int z = 0; z < alignment.getSequenceCount(); z = z + 1) {
            String Seq = alignment.getSequence(z).getAlignedSequence();

            for (int ii=0; ii<alignment.getLength(); ii++) {
                char position = Seq.charAt(ii);
                int alphabetIndex=0;
                if (position == gapChar) {
                    alphabetIndex = alphabet.size();
                } else {
                    alphabetIndex = alphabet.indexOf(position);
                }
                yPositions[z][ii] = calculateYPosition(ii, alphabetIndex);
            }
		}		
	}
	
	public void init() { // should be called once after the alignment has been set
		//this.legendRenderer = AbstractLegendRenderer.createDefaultLegendRenderer(alignment.getAlphabet());
        this.alphabet = this.legendRenderer.getAlphabet(); // Alphabet might be modified by the renderer
		
	    calculateSize();		
		initializeArrays();
		if (primaryGraphics==null) { // draw for the first time
			PGraphics gp = papplet.createPrimaryGraphics(getDrawingAreaWidth(), getDrawingAreaHeight(), PApplet.JAVA2D);
			papplet.g = gp;
			papplet.noLoop();
		}
		this.g = createProcessingGraphics();
		int alpha=min(255, 6000 / alignment.getSequenceCount());
		this.bundleColor = new Color(DEFAULT_BUNDLE_COLOR.getRed(), DEFAULT_BUNDLE_COLOR.getGreen(), DEFAULT_BUNDLE_COLOR.getBlue(), alpha);
		prerenderSelectionMarkers();
		prerenderSelectionCaret();

	}
	
	public void renderBackground () {
		backgroundImageLegend = drawBackgroundLegend();
		backgroundImageHorizontalLines = drawBackgroundHorizontalLines();
		backgroundImageVerticalLines = drawBackgroundVerticalLines();
	}
	
	public void renderAllSequences() {
		int seqCount = alignment.getSequenceCount();
		int[] selectedSequences = new int[seqCount];
		for (int i=0;i<seqCount;i++){
			selectedSequences[i]=i;
		}
		sequenceImage = drawSequences(selectedSequences, bundleColor);
	}
	
	public void renderSelectedSequences(int[] selectionIndices) {
		selectedSequenceImage = drawSequences(selectionIndices, SELECTED_BUNDLE_COLOR);		
	}
	
	public void renderSelectionMarkers(Iterable<GridPoint> selectedCells) {
		if (!selectedCells.iterator().hasNext()) {
			this.selectionMarkerLayer=null;
		}
		
		this.selectionMarkerLayer = new BufferedImage(drawingAreaWidth, drawingAreaHeight, BufferedImage.TYPE_INT_ARGB);			
		Graphics2D g2 = selectionMarkerLayer.createGraphics();
		for (GridPoint gp:selectedCells) {
			g2.drawImage(this.selectionMarker, columnToXLeft(gp.x), rowToYTop(gp.y),null);
		}
		g2.dispose();
	}
	
	private void prerenderSelectionMarkers() {
//		this.rowSelectionMarker = new BufferedImage(drawingAreaWidth, cellHeight, BufferedImage.TYPE_INT_ARGB);
//		this.colSelectionMarker = new BufferedImage(cellWidth(), drawingAreaHeight, BufferedImage.TYPE_INT_ARGB);		
//		Graphics2D gRow = rowSelectionMarker.createGraphics();
//		Graphics2D gCol = colSelectionMarker.createGraphics();
//		gCol.setColor(SELECTION_MARKER_COLOR);
//		gRow.setColor(SELECTION_MARKER_COLOR);
//		gCol.fillRect(0, rowToYTop(0), cellWidth(), rowToYTop(alphabet.size()+1)-rowToYTop(0));
//		gRow.fillRect(0, 0, columnToXRight(alignment.getLength()-1), cellHeight);
		this.selectionMarker = new BufferedImage(cellWidth(), cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = selectionMarker.createGraphics();
		g.setColor(SELECTION_MARKER_COLOR);
		g.fillRect(0, 0, cellWidth(), cellHeight);
		g.dispose();
	}
	
	private void prerenderSelectionCaret() {
		this.selectionCaret = new BufferedImage(cellWidth(), cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = selectionCaret.createGraphics();
		g.setColor(SELECTION_CARET_COLOR);
		g.setStroke(new BasicStroke(3));
		g.drawRect(0, 0, cellWidth()-1, cellHeight-1);
		g.dispose();
	}
	
	public BufferedImage getRowSelectionMarker(int row) {
		return rowSelectionMarker;
	}
	
	public BufferedImage getColSelectionMarker(int col) {
		return colSelectionMarker;
	}
	
	private BufferedImage drawBackgroundHorizontalLines() {
        g.beginDraw();

		g.background (255, 255, 255,255);
        g.smooth();

		// begin draw legend and horizontal lines
        g.stroke(0,0,80,25);
		g.noFill();
		g.line(OFFSET_X, rowToYTop(0), getDrawingAreaWidth(), rowToYTop(0));
        for (int i=0; i<=this.alphabet.size(); i++) {
			g.line(OFFSET_X, rowToYTop(i+1), getDrawingAreaWidth(), rowToYTop(i+1));
		}
        // end draw legend
		g.endDraw();
		return (BufferedImage) g.get().getNative();        		
	}
	
	private BufferedImage drawBackgroundLegend() {
		BufferedImage legend = legendRenderer.renderLegend(this.g, cellHeight, OFFSET_Y);
		return legend;
	}
	
	private BufferedImage drawBackgroundVerticalLines() {
        g.beginDraw();

		g.background (0,0,0,0);
        g.smooth();
        //stroke (0, 0, 80, alpha);

        // begin draw vertical divider lines
        g.stroke(0,0,80,25);
		g.fill(0,0,80,255);
		g.textAlign(g.CENTER);
		g.textSize(TEXT_SIZE_COL_NUMBERS);
        int xpos = columnToXLeft(0); //getBundleIndent()-getAlignmentPanel().getSplitPane().getDividerSize()/2;
        g.line(xpos, OFFSET_Y, xpos, rowToYTop(alphabet.size()+1));
        for (int i=0;i<alignment.length();i++) {
            xpos = columnToXLeft(i+1);
            g.line(xpos, OFFSET_Y, xpos, rowToYTop(alphabet.size()+1));
			int xposchar = columnToXCenter(i);
			g.text(i+1, xposchar, OFFSET_Y-5);
        }
        //line(30,1,30,100);
        g.strokeWeight(1);
        // end draw divider line
		g.endDraw();
		return (BufferedImage) g.get().getNative();        		
		
	}
	
	private Image drawSequences(int[] selectedSequences, Color color) {
		g.beginDraw();
		g.background (0, 0, 0,0);
        g.smooth();
		g.noFill();
		
        for (int z : selectedSequences) {
            g.beginShape();
			g.stroke(color.getRed(),color.getGreen(),color.getBlue(),color.getAlpha());
			g.vertex(columnToXLeft(0), yPositions[z][0]);
            for (int y = 1; y < alignment.getLength()-1; y++) {
                g.bezierVertex (columnToXCenter(y-1)+tangL,  yPositions[z][y-1], columnToXCenter(y)-tangR,  yPositions[z][y], columnToXCenter(y),  yPositions[z][y]);
            }
			int y = alignment.getLength()-1; // last vertex
			g.bezierVertex (columnToXCenter(y-1)+tangL,  yPositions[z][y-1], columnToXRight(y)-tangR,  yPositions[z][y], columnToXRight(y),  yPositions[z][y]);
			g.endShape();
        }
		g.endDraw();
        return (Image) g.get().getNative();        
    }

	public int rowToYTop(int row) {
		return OFFSET_Y + row*cellHeight;
	} 
	
	private int cellWidth() {
		//return view.getAlignmentPanel().getAlignmentView().getCharBoxSize()+2;
		return this.cellWidth;
	}
   	private void calculateSize() {
		cellHeight = maxBundleWidth + 4;
		baseY = maxBundleWidth + 1;
		drawingAreaHeight = 2 * OFFSET_Y + (alphabet.size()+1) * cellHeight;
		drawingAreaWidth = columnToXRight(alignment.getLength())+20;
    }

    private int calculateYPosition(int colIndex, int alphabetIndex) {
        cumulativeOffset[colIndex][alphabetIndex] ++;
        int y = OFFSET_Y + (cellHeight-maxBundleWidth)/2 + 1 + alphabetIndex * cellHeight + cumulativeOffset[colIndex][alphabetIndex] % maxBundleWidth;        
        return y;
    }
    
    
    protected int columnToXCenter(int column) {
        int x;
        x = (columnToXLeft(column)+columnToXRight(column))/2;            
        if (column==alignment.getLength()-1) {
            //x+=view.getAlignmentPanel().getAlignmentView().getCharBoxSize()/2;            
        }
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
		} else if (p.x>columnToXRight(this.alignment.getLength()-1)) {
			column=GridPoint.OUT_OF_RANGE;
		} else {
			int tmp = xTranslated - ((cellWidth()-2) / 2);
			column = (int) Math.floor(tmp / cellWidth());
		}
		
		if (yTranslated<0) {
			row = GridPoint.HEADER;
		} else if (yTranslated>(this.alphabet.size()+1)*cellHeight) {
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


    class PAppletHack extends PApplet {
        
        public PGraphics createPrimaryGraphics(int w, int h, String renderer) {
            return makeGraphics(w,h,renderer,null,true);
            
        }
    }
    
}
