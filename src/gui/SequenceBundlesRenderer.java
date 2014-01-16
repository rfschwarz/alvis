/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.Alvis;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DirectColorModel;
import java.awt.image.RenderedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import processing.core.PApplet;
import static processing.core.PApplet.min;
import static processing.core.PConstants.LINES;
import processing.core.PGraphics;
import processing.core.PImage;
import processing.data.StringList;

/**
 *
 * @author rfs
 */
public class SequenceBundlesRenderer {
	private Image backgroundImage;
	private Image sequenceImage;
	private Image selectedSequenceImage;
	
	private int[][] yPositions;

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
	 * @return the backgroundImage
	 */
	public Image getBackgroundImage() {
		return this.backgroundImage;
	}

	/**
	 * @return the sequenceImages
	 */
	public Image getSequenceImage() {
		return this.sequenceImage;
	}

    private final int OFFSET_X=10; // space between left edge of drawing area and the legend
    private final int OFFSET_Y = 20; // space between top edge of drawing area and the plot
    private final int TEXT_SIZE=15;
	public final Color DEFAULT_BUNDLE_COLOR=new Color(0,0,80);
	public final Color SELECTED_BUNDLE_COLOR=Color.RED;
	private Color bundleColor;
	
    //int baseX = 25; // step size in X direction (effectively X-axis zoom)
    int baseY = 20;//45; // step size in the Y direction (effectively Y-axis zoom)
    int tangL = 20; // curvature of the bundles
    int tangR = 20;
    private int bundleIndent = 50; // start position X of the bundles

    int maxBundleWidth = 15;

    int alignmentLength;
    int alphabetSize;

    StringList inventory;
    int [] [] Err;

    private int drawingAreaHeight = 300;
    private int drawingAreaWidth = 1000;
    
    private SequenceBundlesView view;

    private PGraphics g;
	private PGraphics primaryGraphics;
	private PAppletHack papplet = new PAppletHack();
    private int[][] cumulativeOffset;
    private char gapChar;
	private int cellHeight;
	
	//private byte[][] sequenceImages; // compressed images
	//private byte[] backgroundImage;
    
    
    
    public SequenceBundlesRenderer(SequenceBundlesView view, char gapChar) {
        this.view = view;
        this.gapChar=gapChar;
    }


	private PGraphics createProcessingGraphics() {
		PGraphics g = papplet.createGraphics(getDrawingAreaWidth(), getDrawingAreaHeight(), PApplet.JAVA2D);
		return g;
	}

	private void initializeArrays() {
        MultipleAlignment alignment = getAlignmentPanel().getAlignmentView().getAlignment();        				
        cumulativeOffset = new int [alignmentLength] [alphabetSize+1]; // acount for the GAP char, and for not found characters which will return -1 in the index
        yPositions = new int[alignment.getSequenceCount()][alignmentLength];
        
        for (int z = 0; z < alignment.getSequenceCount(); z = z + 1) {
            String Seq = alignment.getSequence(z).getAlignedSequence();

            for (int ii=0; ii<alignmentLength; ii++) {
                char position = Seq.charAt(ii);
                int alphabetIndex=0;
                if (position == gapChar) {
                    alphabetIndex = alignment.getAlphabet().size();
                } else {
                    alphabetIndex = alignment.getAlphabet().indexOf(position);
                }
                yPositions[z][ii] = calculateYPosition(ii, alphabetIndex);
            }
		}		
	}
	
	public void init() { // should be called once after the alignment has been set
        MultipleAlignment alignment = getAlignmentPanel().getAlignmentView().getAlignment();        		
		this.alignmentLength = alignment.getLength();
        this.alphabetSize = alignment.getAlphabet().size();
		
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
	}
	
	public void renderBackground () {
		backgroundImage = drawBackground();
	}
	
	public void renderAllSequences() {
		int seqCount = view.getAlignmentPanel().getAlignmentView().getAlignment().getSequenceCount();
		int[] selectedSequences = new int[seqCount];
		for (int i=0;i<seqCount;i++){
			selectedSequences[i]=i;
		}
		sequenceImage = drawSequences(selectedSequences, bundleColor);
	}
	
	public void renderSelectedSequences(int[] selectionIndices) {
		selectedSequenceImage = drawSequences(selectionIndices, SELECTED_BUNDLE_COLOR);		
	}
	
	private BufferedImage drawBackground() {
		//PGraphics g = createProcessingGraphics();
        MultipleAlignment alignment = getAlignmentPanel().getAlignmentView().getAlignment();        
        
        g.beginDraw();

		g.background (255, 255, 255,255);
        g.smooth();
        //stroke (0, 0, 80, alpha);

        // begin draw vertical divider lines
        g.stroke(0,0,80,25);
        int xpos = columnToXLeft(0); //getBundleIndent()-getAlignmentPanel().getSplitPane().getDividerSize()/2;
        g.line(xpos, OFFSET_Y, xpos, OFFSET_Y + (alphabetSize+1)*cellHeight);
        for (int i=0;i<alignment.length();i++) {
            xpos = columnToXRight(i);
            g.line(xpos, OFFSET_Y, xpos, OFFSET_Y + (alphabetSize+1)*cellHeight);
        }
        //line(30,1,30,100);
        g.strokeWeight(1);
        // end draw divider line
        
        // begin draw legend and horizontal lines
        g.textSize(TEXT_SIZE);
        g.fill(0,0,80,255);
		int fontSize = cellHeight - 2;
		g.textSize(fontSize);
		g.line(OFFSET_X, OFFSET_Y, getDrawingAreaWidth(), OFFSET_Y);
        for (int i=0; i<=alignment.getAlphabet().size(); i++) {
            //g.line(OFFSET_X, OFFSET_Y + (i+1)*cellHeight - cellHeight/4, drawingAreaWidth, OFFSET_Y + (i+1)*cellHeight - cellHeight/4);
			g.line(OFFSET_X, OFFSET_Y + (i+1)*cellHeight, getDrawingAreaWidth(), OFFSET_Y + (i+1)*cellHeight);
            // ideally we should compute the actual size of the characters in pixel instead of 
			// using the rough estimate fontSize-5 to center the characters correctly
			int pos = OFFSET_Y + (i+1) * cellHeight - (cellHeight-(fontSize-5))/2; 
            if (i<alignment.getAlphabet().size()) {
                g.text(alignment.getAlphabet().characterAt(i).toString().toUpperCase(), OFFSET_X, pos);
            } else {
                g.text(gapChar, OFFSET_X, pos);
            }
        }
        // end draw legend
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
			g.vertex(columnToXCenter(0), yPositions[z][0]);

            for (int y = 1; y < alignmentLength; y++) {
                g.bezierVertex (columnToXCenter(y-1)+tangL,  yPositions[z][y-1], columnToXCenter(y)-tangR,  yPositions[z][y], columnToXCenter(y),  yPositions[z][y]);
            }
            g.endShape();
        }
		g.endDraw();
        return (Image) g.get().getNative();        
    }

   	public void calculateSize() {
		cellHeight = maxBundleWidth + 4;
		baseY = maxBundleWidth + 1;
		drawingAreaHeight = 2 * OFFSET_Y + (alphabetSize+1) * cellHeight;
        drawingAreaWidth = Math.max(columnToXRight(alignmentLength)+20,view.getWidth());
    }

    private int calculateYPosition(int colIndex, int alphabetIndex) {
        cumulativeOffset[colIndex][alphabetIndex] ++;
        int y = OFFSET_Y + (cellHeight-maxBundleWidth)/2 + 1 + alphabetIndex * cellHeight + cumulativeOffset[colIndex][alphabetIndex] % maxBundleWidth;        
        return y;
    }
    
    
    private int columnToXCenter(int column) {
        int x;
        x = columnToXLeft(column)+getAlignmentPanel().getAlignmentView().getCharBoxSize()/2;            
        if (column==alignmentLength-1) {
            x+=getAlignmentPanel().getAlignmentView().getCharBoxSize()/2;            
        }
        return x;
    }
    
    private int columnToXLeft(int column) {
        int x;
        x = (int) getAlignmentPanel().getAlignmentView().columnToX(column);
        return x + getBundleIndent();
    }
    
    private int columnToXRight(int column) {
        int x;
        x = columnToXLeft(column) + getAlignmentPanel().getAlignmentView().getCharBoxSize();
        if (column==0 || column==alignmentLength-1) { // add space for end shape
            x+=getAlignmentPanel().getAlignmentView().getCharBoxSize()/2;
        }
        return x;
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
     * @return the alignmentPanel
     */
    public MultipleAlignmentPanel getAlignmentPanel() {
        return view.getAlignmentPanel();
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

    class PAppletHack extends PApplet {
        
        public PGraphics createPrimaryGraphics(int w, int h, String renderer) {
            return makeGraphics(w,h,renderer,null,true);
            
        }
    }
    
}
