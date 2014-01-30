/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import gui.sequencebundles.SequenceBundlesPanel;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.MultipleAlignmentPanel;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.MultipleAlignmentPanelExtension;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Map;
import javax.swing.JSplitPane;
import javax.swing.JViewport;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 *
 * @author rfs
 * Coordinates synchronisation of a SequenceBundlesView and a MultipleAlignmentPanel
 */
public class SequenceBundlesAlignmentViewManager {
	private final SequenceBundlesPanel bundlesView;
	private final MultipleAlignmentPanelExtension alignmentPanel;
	
	public SequenceBundlesAlignmentViewManager(SequenceBundlesPanel bv, MultipleAlignmentPanelExtension ap) {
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
            }
        });
		
		
        alignmentPanel.getAlignmentScrollPane().getViewport().addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                Object source = e.getSource();
                if (source instanceof JViewport) {
                    JViewport vp = (JViewport) source;
                    Point position = vp.getViewPosition();
                    bundlesView.getBundlesScrollPane().getViewport().setViewPosition(new Point(position.x, 0));
                }
            }
        });
		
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
		bundlesView.setAlignment(alignment);
		// sync selection models
		bundlesView.setSequenceSelectionModel(alignmentPanel.getNameList().getSelectionModel()); 
		bundlesView.setAlignmentSelectionModel(alignmentPanel.getAlignmentView().getSelectionModel());
	}
	
	public void setSequenceGroups(Map<Sequence,Integer> groups) {
		alignmentPanel.setSequenceGroups(groups);
		bundlesView.setSequenceGroups(groups);
	}
}
