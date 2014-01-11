package gui;

import alvis.Alvis;
import alvis.AlvisDataModel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentView;
import java.awt.Dimension;
import java.awt.Point;
import java.awt.ScrollPane;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ComponentListener;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.swing.BoundedRangeModel;
import javax.swing.JFrame;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import processing.core.*; 
import processing.data.*; 


public class SequenceBundles extends PApplet {

    //import processing.pdf.*;
    //PFont didact;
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
    private MultipleAlignmentPanelExtension alignmentPanel;

    public SequenceBundles(MultipleAlignmentPanelExtension alignmentPanel){
        this.alignmentPanel = alignmentPanel;
        this.alignmentLength = alignmentPanel.getAlignmentView().getAlignment().getLength();
        this.alphabetSize = alignmentPanel.getAlignmentView().getAlignment().getAlphabet().size();
    }

    public void setDrawingAreaHeight(int height) {
        this.drawingAreaHeight = height;

        Dimension d = calculateSize();
        setPreferredSize(d);
    }
    
    public void setDrawingAreaWidth(int width) {
        this.drawingAreaWidth = width;

        Dimension d = calculateSize();
        setPreferredSize(d);
    }
    

    public Dimension calculateSize() {
        baseY = (drawingAreaHeight - (2 * getOffsetY())) / alphabetSize;
        baseX = (drawingAreaWidth - (2 * getOffsetX())) / (3 * alignmentLength);
        
        Width = drawingAreaWidth;
        Height = drawingAreaHeight;

        Dimension d = new Dimension(Width, Height);
        return(d);
    }

    private void matchAlignmentPanelSliderPosition() {
        JSplitPane split = alignmentPanel.getSplitPane();
        int offsetX = split.getDividerLocation() + split.getDividerSize();        
        setOffsetX(offsetX);
        double sketchWidth = alignmentPanel.getAlignmentView().columnToX(Alvis.getInstance().getDataModel().getBzAlignment().length());
        sketchWidth += offsetX;
        setDrawingAreaWidth((int)sketchWidth);
    }

    public void post() {
    }

    @Override
    public void setup () {
        int sketchHeight = 400;//scrBundles.getViewportSize().height - 5;
        setDrawingAreaHeight(sketchHeight);
        
        //calculateSize();
        size(Width,Height);
        noLoop();
        registerMethod("post", this);
        alignmentPanel.getSplitPane().addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, new PropertyChangeListener(){
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                matchAlignmentPanelSliderPosition();
            }
        });
        matchAlignmentPanelSliderPosition();
        
        alignmentPanel.getAlignmentScrollPane().getViewport().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Object source = e.getSource();
                if (source instanceof JViewport) {
                    JViewport vp = (JViewport) source;
                    Point position = vp.getViewPosition();
                    if (getParent() instanceof JViewport) {
                        JViewport vw = (JViewport) getParent();
                        vw.setViewPosition(new Point(position.x, 0));
                    }
                }
            }
        });
        
         
        if (getParent() instanceof JViewport) {
            final JViewport vw = (JViewport) getParent();
            vw.setScrollMode(JViewport.BLIT_SCROLL_MODE);
            vw.addComponentListener(new ComponentAdapter() {
                @Override
                public void componentResized(ComponentEvent e) {
                    setDrawingAreaHeight(vw.getExtentSize().height);
                }
            });
        } 
    }

    public void draw () {
        MultipleAlignment alignment = alignmentPanel.getAlignmentView().getAlignment();        
        Err = new int [alignmentLength] [alphabetSize];
        Base = new int[alignmentLength];

        background (255, 255, 255);
        smooth();
        //stroke (0, 0, 80, alpha);

        // begin draw divider line
        beginShape(LINES);
        stroke(0,0,80,25);
        int xpos = getOffsetX()-alignmentPanel.getSplitPane().getDividerSize()/2;
        line(xpos, 5, xpos, drawingAreaHeight-5);
        //line(30,1,30,100);
        strokeWeight(1);
        endShape(LINES);
        // end draw divider line
        
        // begin draw legend
        textSize(TEXT_SIZE);
        fill(0,0,80,255);
        for (int i=0; i<=alignment.getAlphabet().size(); i++) {
            line(OFFSET_LEGEND_X, getOffsetY() + i*baseY - baseY/4, drawingAreaWidth, getOffsetY() + i*baseY - baseY/4);
            int pos = getOffsetY() + i * baseY + baseY/2;
            if (i<alignment.getAlphabet().size()) {
                text(alignment.getAlphabet().characterAt(i).toString().toUpperCase(), OFFSET_LEGEND_X, pos);
            } else {
                text(GAP_CHAR, OFFSET_LEGEND_X, pos);
            }
        }
        noFill();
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

            beginShape();
            stroke(0,0,80,min(255, 6000 / alignment.getSequenceCount()));
            //vertex (getOffsetX(), Base[0]);
            vertex(columnToX(0), Base[0]);
            //bezierVertex ( getOffsetX()+tangL,  Base[0],  getOffsetX()+1*baseX-tangR,  Base[0],  getOffsetX()+1*baseX,  Base[0]);
            //bezierVertex ( columnToX(0)+tangL,  Base[0],  columnToX(1)-tangR,  Base[0],  columnToX(1),  Base[0]);

            for (int y = 1; y < alignmentLength; y++) {
//                bezierVertex ( getOffsetX()+((3*y)+1)*baseX+tangL,  Base[y+0],  getOffsetX()+((3*y)+3)*baseX-tangR,  Base[y+1],  getOffsetX()+((3*y)+3)*baseX,  Base[y+1]);
//                bezierVertex ( getOffsetX()+((3*y)+3)*baseX+tangL,  Base[y+1],  getOffsetX()+((3*y)+4)*baseX-tangR,  Base[y+1],  getOffsetX()+((3*y)+4)*baseX,  Base[y+1]);
                bezierVertex (columnToX(y-1)+tangL,  Base[y-1], columnToX(y)-tangR,  Base[y], columnToX(y),  Base[y]);
                bezierVertex (columnToX(y)+tangL,  Base[y], columnToX(y)-tangR+10,  Base[y], columnToX(y)+10,  Base[y]);
            }
            
            endShape ();
        }
    }
    
    private int columnToX(int column) {
        int x;
        if (column<(alignmentLength-1)) {
            x = (int) (alignmentPanel.getAlignmentView().columnToX(column)+alignmentPanel.getAlignmentView().columnToX(column+1))/2;
        } else {
            x= (int) (alignmentPanel.getAlignmentView().columnToX(column)+drawingAreaWidth-getOffsetX())/2;
        }
        return x + getOffsetX();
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
        if (isShowing()) {
            redraw();
        }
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
        if (isShowing()) {
            redraw();
        }
    }
}