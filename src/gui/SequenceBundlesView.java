/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import res.ResourceManager;

/**
 *
 * @author rfs
 */
public class SequenceBundlesView extends JScrollPane {
    private MultipleAlignmentPanel alignmentPanel;
    private JLabel lblImage;
    private char gapChar;
    
    public SequenceBundlesView(MultipleAlignmentPanel alignmentPanel, char gapChar) {
        this.alignmentPanel = alignmentPanel;
        this.gapChar = gapChar;
        this.lblImage = new JLabel();
        init();
    }

    protected void init() {
		lblImage.setBackground(Color.WHITE);
		this.setBackground(Color.WHITE);
		this.getViewport().setBackground(Color.WHITE);
        this.getViewport().setView(lblImage);
        this.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		this.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        this.lblImage.setHorizontalAlignment(SwingConstants.LEFT);
        this.lblImage.setFont(new Font("Sans", Font.PLAIN, 24));
        
        getAlignmentPanel().getSplitPane().addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, new PropertyChangeListener(){
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                redraw();
            }
        });
        
        getAlignmentPanel().getAlignmentScrollPane().getViewport().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Object source = e.getSource();
                if (source instanceof JViewport) {
                    JViewport vp = (JViewport) source;
                    Point position = vp.getViewPosition();
                    getViewport().setViewPosition(new Point(position.x, 0));
                }
            }
        });
    }

    private void matchAlignmentPanelSliderPosition(SequenceBundlesRenderer renderer) {
        JSplitPane split = getAlignmentPanel().getSplitPane();
        int offsetX = split.getDividerLocation() + split.getDividerSize();        
        renderer.setBundleIndent(offsetX);
        //renderer.setDrawingAreaHeight(getHeight());
    }
    
    protected void redraw() {
        displaySandclock();
        SequenceBundlesRenderer renderer =  new SequenceBundlesRenderer(this, gapChar);
        matchAlignmentPanelSliderPosition(renderer);
        renderer.execute();
    }

    protected void displaySandclock() {
        if (getLblImage().getIcon()!=ResourceManager.SANDCLOCK_BLACK_SMALL) {
            getLblImage().setHorizontalAlignment(SwingConstants.CENTER);
            getLblImage().setIcon(ResourceManager.SANDCLOCK_BLACK_SMALL);            
        }
    }
    
    /**
     * @return the alignmentPanel
     */
    public MultipleAlignmentPanel getAlignmentPanel() {
        return alignmentPanel;
    }

    /**
     * @return the lblImage
     */
    public JLabel getLblImage() {
        return lblImage;
    }
    
}
