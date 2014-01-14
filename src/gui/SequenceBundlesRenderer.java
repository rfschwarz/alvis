/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.Alvis;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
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
import processing.data.StringList;

/**
 *
 * @author rfs
 */
public class SequenceBundlesRenderer extends SwingWorker<Image, Object>{
    private final int OFFSET_X=10; // space between left edge of drawing area and the legend
    private final int OFFSET_Y = 20; // space between top edge of drawing area and the plot
    private final int TEXT_SIZE=15;

    int alpha = 3;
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
    private PAppletHack papplet = new PAppletHack();
    private int[][] cumulativeOffset;
    private char gapChar;
	private int cellHeight;
    
    
    
    public SequenceBundlesRenderer(SequenceBundlesView view, char gapChar) {
        this.view = view;
        this.gapChar=gapChar;
    }

    
    @Override
    public Image doInBackground () {
        MultipleAlignment alignment = getAlignmentPanel().getAlignmentView().getAlignment();        
        if (alignment == null || drawingAreaHeight==0 || drawingAreaWidth==0) {
            return null;
        }
        
        // init graphics context
        this.alignmentLength = alignment.getLength();
        this.alphabetSize = alignment.getAlphabet().size();

        calculateSize();
        g = papplet.createGraphics(drawingAreaWidth, drawingAreaHeight, PApplet.JAVA2D);
        papplet.g = g;
        papplet.noLoop();
        
        g.beginDraw();
       
        cumulativeOffset = new int [alignmentLength] [alphabetSize+2]; // acount for the GAP char, and for not found characters which will return -1 in the index
        int[] yPositions = new int[alignmentLength];

        g.background (255, 255, 255);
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
		g.line(OFFSET_X, OFFSET_Y, drawingAreaWidth, OFFSET_Y);
        for (int i=0; i<=alignment.getAlphabet().size(); i++) {
            //g.line(OFFSET_X, OFFSET_Y + (i+1)*cellHeight - cellHeight/4, drawingAreaWidth, OFFSET_Y + (i+1)*cellHeight - cellHeight/4);
			g.line(OFFSET_X, OFFSET_Y + (i+1)*cellHeight, drawingAreaWidth, OFFSET_Y + (i+1)*cellHeight);
            // ideally we should compute the actual size of the characters in pixel instead of 
			// using the rough estimate fontSize-5 to center the characters correctly
			int pos = OFFSET_Y + (i+1) * cellHeight - (cellHeight-(fontSize-5))/2; 
            if (i<alignment.getAlphabet().size()) {
                g.text(alignment.getAlphabet().characterAt(i).toString().toUpperCase(), OFFSET_X, pos);
            } else {
                g.text(gapChar, OFFSET_X, pos);
            }
        }
        g.noFill();
        // end draw legend
        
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
                // alphabetIndex now ranges from [-1; alphabetSize] due to missing characters (-1) and the GAP_CHAR
                alphabetIndex+=1;
                yPositions[ii] = calculateYPosition(ii, alphabetIndex);
            }

            g.stroke(0,0,80,min(255, 6000 / alignment.getSequenceCount()));
            g.beginShape();
            g.vertex(columnToXCenter(0), yPositions[0]);

            for (int y = 1; y < alignmentLength; y++) {
                g.bezierVertex (columnToXCenter(y-1)+tangL,  yPositions[y-1], columnToXCenter(y)-tangR,  yPositions[y], columnToXCenter(y),  yPositions[y]);
            }
            g.endShape();
        }
        return (Image) g.get().getNative();        
    }

	public void calculateSize() {
		cellHeight = maxBundleWidth + 4;
		baseY = maxBundleWidth + 1;
		drawingAreaHeight = 2 * OFFSET_Y + (alphabetSize+1) * cellHeight;
        drawingAreaWidth = Math.max(columnToXCenter(alignmentLength)+20,view.getWidth());
    }

    private int calculateYPosition(int colIndex, int alphabetIndex) {
        cumulativeOffset[colIndex][alphabetIndex] ++;
        int y = OFFSET_Y + (cellHeight-maxBundleWidth)/2 + 1 + alphabetIndex * cellHeight + cumulativeOffset[colIndex][alphabetIndex] % maxBundleWidth;        
        return y;
    }
    
    public void done() {
        Image img=null;
        try {
            img = get();
        } catch (InterruptedException ignore) {
            System.out.println(ignore);
        } catch (java.util.concurrent.ExecutionException e) {
            System.out.println(e);
        }
        
        ImageIcon imgIcon = null;
        if (img!=null) {
            imgIcon=new ImageIcon(img);
        }
        this.view.getLblImage().setHorizontalAlignment(SwingConstants.LEFT);
        this.view.getLblImage().setText("");
        this.view.getLblImage().setIcon(imgIcon);
        this.view = null;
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

    class PAppletHack extends PApplet {
        @Override
        public PGraphics createGraphics(int w, int h, String renderer) {
            return makeGraphics(w,h,renderer,null,true);
            
        }
    }
    
}
