/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.Alvis;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import processing.core.PApplet;
import processing.core.PGraphics;
import processing.core.PImage;

/**
 *
 * @author rfs
 */
public class SequenceBundlesView extends JViewport {
    private MultipleAlignmentPanelExtension alignmentPanel;
    private SequenceBundlesRenderer renderer;
    private JLabel lblImage;
    private Timer timer;
    private boolean okToRedraw=true;
    private static final int REDRAW_DELAY=50;
    
    public SequenceBundlesView(MultipleAlignmentPanelExtension alignmentPanel) {
        this.alignmentPanel = alignmentPanel;
        this.renderer = new SequenceBundlesRenderer(this);
        this.lblImage = new JLabel();
        this.setView(lblImage);
        init();
    }

    protected void init() {
        getAlignmentPanel().getSplitPane().addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, new PropertyChangeListener(){
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                //matchAlignmentPanelSliderPosition();
                //invalidate();
                redraw();
            }
        });
        //matchAlignmentPanelSliderPosition();
        
        getAlignmentPanel().getAlignmentScrollPane().getViewport().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Object source = e.getSource();
                if (source instanceof JViewport) {
                    JViewport vp = (JViewport) source;
                    Point position = vp.getViewPosition();
                    setViewPosition(new Point(position.x, 0));
                }
            }
        });

        timer = new Timer(REDRAW_DELAY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                okToRedraw=true;
            }
        });
        timer.setRepeats(true);
        timer.start();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                redraw();
            }
        });

        
    }

    private void matchAlignmentPanelSliderPosition() {
        JSplitPane split = getAlignmentPanel().getSplitPane();
        int offsetX = split.getDividerLocation() + split.getDividerSize();        
        renderer.setOffsetX(offsetX);
        double sketchWidth = getAlignmentPanel().getAlignmentView().columnToX(Alvis.getInstance().getDataModel().getBzAlignment().length());
        sketchWidth += offsetX;
        renderer.setDrawingAreaWidth((int)sketchWidth);
        renderer.setDrawingAreaHeight(getHeight());
    }
    
    protected void redraw() {
        if (!okToRedraw) return;
        
        matchAlignmentPanelSliderPosition();
        Image img = renderer.draw();
        ImageIcon imgIcon = null;
        if (img!=null) {
            imgIcon=new ImageIcon(img);
        }
        lblImage.setIcon(imgIcon);
        okToRedraw = true;
    }

    protected void paintComponent(Graphics g) {
        //redraw(g);
        super.paintComponent(g);        
    }
    /**
     * @return the alignmentPanel
     */
    public MultipleAlignmentPanelExtension getAlignmentPanel() {
        return alignmentPanel;
    }
    
}
