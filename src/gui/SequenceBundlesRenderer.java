/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.Alvis;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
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
public class SequenceBundlesRenderer {
    final int OFFSET_LEGEND_X=10;
    final int TEXT_SIZE=15;

    int alpha = 3;
    //int txtSize = 10;
    int baseX = 25; // step size in X direction (effectively X-axis zoom)
    int baseY = 20;//45; // step size in the Y direction (effectively Y-axis zoom)
    int tangL = 20;
    int tangR = 20;
    private int offsetX = 50; // start position X of the bundles
    private int offsetY = 50; // start position Y of the bundles
    int offset = 15;

    int alignmentLength;
    int alphabetSize;

    StringList inventory;
    int [] Base;
    int [] [] Err;

    int Width=0;
    int Height=0;

    char GAP_CHAR = '-';

    private int drawingAreaHeight = 300;
    private int drawingAreaWidth = 1000;
    
    private SequenceBundlesView view;

    private PGraphics g;
    private PAppletHack papplet = new PAppletHack();
    
    public SequenceBundlesRenderer(SequenceBundlesView view) {
        this.view = view;
    }

    
    public Image draw () {
        MultipleAlignment alignment = getAlignmentPanel().getAlignmentView().getAlignment();        
        if (alignment == null || drawingAreaHeight==0 || drawingAreaWidth==0) {
            return null;
        }
        
        // init graphics context
        this.alignmentLength = alignment.getLength();
        this.alphabetSize = alignment.getAlphabet().size();
        
        g = papplet.createGraphics(drawingAreaWidth, drawingAreaHeight, PApplet.JAVA2D);
        papplet.g = g;
        papplet.noLoop();
        calculateSize();
        
        g.beginDraw();
       
        Err = new int [alignmentLength] [alphabetSize];
        Base = new int[alignmentLength];

        g.background (255, 255, 255);
        g.smooth();
        //stroke (0, 0, 80, alpha);

        // begin draw divider line
        g.stroke(0,0,80,25);
        int xpos = getOffsetX()-getAlignmentPanel().getSplitPane().getDividerSize()/2;
        g.line(xpos, 5, xpos, drawingAreaHeight-5);
        //line(30,1,30,100);
        g.strokeWeight(1);
        // end draw divider line
        
        // begin draw legend
        g.textSize(TEXT_SIZE);
        g.fill(0,0,80,255);
        for (int i=0; i<=alignment.getAlphabet().size(); i++) {
            g.line(OFFSET_LEGEND_X, getOffsetY() + i*baseY - baseY/4, drawingAreaWidth, getOffsetY() + i*baseY - baseY/4);
            int pos = getOffsetY() + i * baseY + baseY/2;
            if (i<alignment.getAlphabet().size()) {
                g.text(alignment.getAlphabet().characterAt(i).toString().toUpperCase(), OFFSET_LEGEND_X, pos);
            } else {
                g.text(GAP_CHAR, OFFSET_LEGEND_X, pos);
            }
        }
        g.noFill();
        // end draw legend
        
        for (int z = 0; z < alignment.getSequenceCount(); z = z + 1) {
            String Seq = alignment.getSequence(z).getAlignedSequence();

            for (int v = 0; v < alignmentLength; v = v + 1) {
                for (int w = 0; w < alphabetSize; w++) {
                    Err [v] [w] = Err [v] [w] + 1;

                    for (int x = 0; x < alignmentLength; x = x + 1) {
                        char position;
                        position = Seq.charAt(x);
                        int alphabetIndex=0;
                        if (position == GAP_CHAR) {
                            alphabetIndex = alignment.getAlphabet().size();
                        } else {
                            alphabetIndex = alignment.getAlphabet().indexOf(position);
                        }
                        Base[x] = getOffsetY() + alphabetIndex * baseY + Err[v][w] % offset;
                    }
                }
            }

            g.stroke(0,0,80,min(255, 6000 / alignment.getSequenceCount()));
            g.beginShape();
            //vertex (getOffsetX(), Base[0]);
            g.vertex(columnToX(0), Base[0]);
            //bezierVertex ( getOffsetX()+tangL,  Base[0],  getOffsetX()+1*baseX-tangR,  Base[0],  getOffsetX()+1*baseX,  Base[0]);
            //bezierVertex ( columnToX(0)+tangL,  Base[0],  columnToX(1)-tangR,  Base[0],  columnToX(1),  Base[0]);

            for (int y = 1; y < alignmentLength; y++) {
//                bezierVertex ( getOffsetX()+((3*y)+1)*baseX+tangL,  Base[y+0],  getOffsetX()+((3*y)+3)*baseX-tangR,  Base[y+1],  getOffsetX()+((3*y)+3)*baseX,  Base[y+1]);
//                bezierVertex ( getOffsetX()+((3*y)+3)*baseX+tangL,  Base[y+1],  getOffsetX()+((3*y)+4)*baseX-tangR,  Base[y+1],  getOffsetX()+((3*y)+4)*baseX,  Base[y+1]);
                g.bezierVertex (columnToX(y-1)+tangL,  Base[y-1], columnToX(y)-tangR,  Base[y], columnToX(y),  Base[y]);
                g.bezierVertex (columnToX(y)+tangL,  Base[y], columnToX(y)-tangR+10,  Base[y], columnToX(y)+10,  Base[y]);
            }
            g.endShape();
        }
        return (Image) g.get().getNative();        
    }
    
    private int columnToX(int column) {
        int x;
        if (column<(alignmentLength-1)) {
            x = (int) (getAlignmentPanel().getAlignmentView().columnToX(column)+getAlignmentPanel().getAlignmentView().columnToX(column+1))/2;
        } else {
            x= (int) (getAlignmentPanel().getAlignmentView().columnToX(column)+drawingAreaWidth-getOffsetX())/2;
        }
        return x + getOffsetX();
    }

    public void setDrawingAreaHeight(int height) {
        this.drawingAreaHeight = height;
    }
    
    public void setDrawingAreaWidth(int width) {
        this.drawingAreaWidth = width;
    }
    

    public Dimension calculateSize() {
        baseY = (drawingAreaHeight - (2 * getOffsetY())) / alphabetSize;
        baseX = (drawingAreaWidth - (2 * getOffsetX())) / (3 * alignmentLength);
        
        Width = drawingAreaWidth;
        Height = drawingAreaHeight;

        Dimension d = new Dimension(Width, Height);
        return(d);
    }
    
    /**
     * @return the offsetX
     */
    public int getOffsetX() {
        return offsetX;
    }

    /**
     * @param offsetX the offsetX to set
     */
    public void setOffsetX(int offsetX) {
        this.offsetX = offsetX;
    }

    /**
     * @return the offsetY
     */
    public int getOffsetY() {
        return offsetY;
    }

    /**
     * @param offsetY the offsetY to set
     */
    public void setOffsetY(int offsetY) {
        this.offsetY = offsetY;
    }

    /**
     * @return the alignmentPanel
     */
    public MultipleAlignmentPanelExtension getAlignmentPanel() {
        return view.getAlignmentPanel();
    }

    class PAppletHack extends PApplet {
        @Override
        public PGraphics createGraphics(int w, int h, String renderer) {
            return makeGraphics(w,h,renderer,null,true);
            
        }
    }
    
}
