/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import com.general.utils.GeneralTools;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentView;
import gui.event.SequenceBundlesMouseEvent;
import gui.event.SequenceBundlesMouseListener;
import java.awt.Point;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.ListSelectionModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

/**
 *
 * @author rfs
 * Coordinates synchronisation of a SequenceBundlesView and a MultipleAlignmentPanel
 */
public class SequenceBundlesAlignmentViewManager {
	private final SequenceBundlesView bundlesView;
	private final MultipleAlignmentPanel alignmentPanel;
	
	public SequenceBundlesAlignmentViewManager(SequenceBundlesView bv, MultipleAlignmentPanel ap) {
		this.bundlesView = bv;
		this.alignmentPanel = ap;
		matchAlignmentPanelSliderPosition();
		setupListeners();
	}
	
	private void setupListeners() {
        alignmentPanel.getSplitPane().addPropertyChangeListener(JSplitPane.DIVIDER_LOCATION_PROPERTY, new PropertyChangeListener(){
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                matchAlignmentPanelSliderPosition();
				bundlesView.redraw();
            }
        });
		
		
        alignmentPanel.getAlignmentScrollPane().getViewport().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Object source = e.getSource();
                if (source instanceof JViewport) {
                    JViewport vp = (JViewport) source;
                    Point position = vp.getViewPosition();
                    bundlesView.getViewport().setViewPosition(new Point(position.x, 0));
                }
            }
        });
		
		// sync selection models
		bundlesView.setSequenceSelectionModel(alignmentPanel.getNameList().getSelectionModel()); 
	}
	
	private void matchAlignmentPanelSliderPosition() {
        JSplitPane split = alignmentPanel.getSplitPane();
        int offsetX = split.getDividerLocation() + split.getDividerSize();        
        bundlesView.setBundlesIndent(offsetX);
    }

	public void setAlignment(MultipleAlignment alignment) {
		alignmentPanel.setAlignment(alignment);
		alignmentPanel.validate();
		bundlesView.clearSelection();
		bundlesView.redraw();
	}
}
