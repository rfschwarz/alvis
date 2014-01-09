package gui;

import alvis.AlvisDataModel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import java.awt.Dimension;
import java.awt.ScrollPane;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;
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

    int XaxisUnits;
    int YaxisUnits;

    StringList inventory;
    int [] Base;
    int [] [] Err;

    int Width=0;
    int Height=0;

    char GAP_CHAR = '-';

    final private AlvisDataModel dataModel;
    private int drawingAreaHeight = 100;
    private int drawingAreaWidth = 1000;

    public SequenceBundles(AlvisDataModel dataModel){
        this.dataModel = dataModel;
        this.XaxisUnits = dataModel.getBzAlignment().getLength();
        this.YaxisUnits = dataModel.getBzAlignment().getAlphabet().size();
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
        baseY = (drawingAreaHeight - (2 * getOffsetY())) / YaxisUnits;
        baseX = (drawingAreaWidth - (2 * getOffsetX())) / (3 * XaxisUnits);
        
        Width = drawingAreaWidth;
        Height = drawingAreaHeight;

        Dimension d = new Dimension(Width, Height);
        return(d);
    }

    public void post() {
    }

    public void setup () {
        //calculateSize();
        size(Width,Height);
        noLoop();
        registerMethod("post", this);
    }

    public void draw () {
        setDrawingAreaHeight(this.getHeight()); // only adjust height
        MultipleAlignment alignment = dataModel.getBzAlignment();        
        Err = new int [XaxisUnits] [YaxisUnits];
        Base = new int[XaxisUnits];

        background (255, 255, 255);
        smooth();
        //stroke (0, 0, 80, alpha);

        beginShape(LINES);
        stroke(0,0,0,255);
        //strokeWeight(20);
        line(drawingAreaWidth-5, 5, drawingAreaWidth-5, drawingAreaHeight-5);
        //line(30,1,30,100);
        strokeWeight(1);
        endShape(LINES);
        
        // begin draw legend
        textSize(TEXT_SIZE);
        fill(0,0,80,255);
        for (int i=0; i<alignment.getAlphabet().size(); i++) {
            int pos = getOffsetY() + i * baseY;
            text(alignment.getAlphabet().characterAt(i).toString().toUpperCase(), OFFSET_LEGEND_X, pos);
        }
        text(GAP_CHAR, OFFSET_LEGEND_X, getOffsetY() + alignment.getAlphabet().size() * baseY);
        noFill();
        // end draw legend
        
        for (int z = 0; z < alignment.getSequenceCount(); z = z + 1) {
            String Seq = alignment.getSequence(z).getAlignedSequence();

            for (int v = 0; v < XaxisUnits; v = v + 1) {
                for (int w = 0; w < YaxisUnits; w++) {
                    Err [v] [w] = Err [v] [w] + 1;

                    for (int x = 0; x < XaxisUnits; x = x + 1) {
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
            //strokeWeight(TOTAL_STROKE_WEIGHT / alignment.getSequenceCount());
            stroke(0,0,80,min(255, 6000 / alignment.getSequenceCount()));
            vertex (getOffsetX(), Base[0]);
            bezierVertex ( getOffsetX()+tangL,  Base[0],  getOffsetX()+1*baseX-tangR,  Base[0],  getOffsetX()+1*baseX,  Base[0]);

            for (int y = 0; y < XaxisUnits-1; y = y + 1) {
                bezierVertex ( getOffsetX()+((3*y)+1)*baseX+tangL,  Base[y+0],  getOffsetX()+((3*y)+3)*baseX-tangR,  Base[y+1],  getOffsetX()+((3*y)+3)*baseX,  Base[y+1]);
                bezierVertex ( getOffsetX()+((3*y)+3)*baseX+tangL,  Base[y+1],  getOffsetX()+((3*y)+4)*baseX-tangR,  Base[y+1],  getOffsetX()+((3*y)+4)*baseX,  Base[y+1]);
            }
            
            endShape ();
        }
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