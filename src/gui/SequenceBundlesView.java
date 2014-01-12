/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.Alvis;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import processing.core.PApplet;
import processing.core.PGraphics;
import processing.core.PImage;
import res.ResourceManager;

/**
 *
 * @author rfs
 */
public class SequenceBundlesView extends JViewport {
    private MultipleAlignmentPanelExtension alignmentPanel;
    private SwingWorker lastRenderer;
    private JLabel lblImage;
    private Timer timer;
    private static final int REDRAW_DELAY=300;
    
    public SequenceBundlesView(MultipleAlignmentPanelExtension alignmentPanel) {
        this.alignmentPanel = alignmentPanel;
        this.lblImage = new JLabel();
        init();
    }

    protected void init() {
        this.setView(lblImage);
        //this.lblImage.setBorder(BorderFactory.createLineBorder(Color.black));
        this.lblImage.setHorizontalAlignment(SwingConstants.LEFT);
        this.lblImage.setFont(new Font("Sans", Font.PLAIN, 24));
        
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

        this.timer = new Timer(REDRAW_DELAY, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                redraw();
            }
        });
        timer.setRepeats(false);
        
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                displaySandclock();
                timer.restart();
            }
        });
    }

    private void matchAlignmentPanelSliderPosition(SequenceBundlesRenderer renderer) {
        JSplitPane split = getAlignmentPanel().getSplitPane();
        int offsetX = split.getDividerLocation() + split.getDividerSize();        
        renderer.setBundleIndent(offsetX);
        renderer.setDrawingAreaHeight(getHeight());
    }
    
    protected void redraw() {
        displaySandclock();
        SequenceBundlesRenderer renderer =  new SequenceBundlesRenderer(this);
        matchAlignmentPanelSliderPosition(renderer);
        renderer.execute();
    }

    protected void displaySandclock() {
        if (getLblImage().getIcon()!=ResourceManager.SANDCLOCK_BLACK_SMALL) {
            getLblImage().setHorizontalAlignment(SwingConstants.CENTER);
            getLblImage().setIcon(ResourceManager.SANDCLOCK_BLACK_SMALL);            
        }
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

    /**
     * @return the lblImage
     */
    public JLabel getLblImage() {
        return lblImage;
    }
    
}
