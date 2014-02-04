/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.MultipleAlignmentPanelExtension;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Map;
import javax.swing.JSplitPane;

/**
 *
 * @author rfs
 * Coordinates synchronisation of a SequenceBundlesView and a MultipleAlignmentPanel
 */
public class SequenceBundlesAlignmentViewManager {
	private final JSequenceBundle bundlesView;
	private final MultipleAlignmentPanelExtension alignmentPanel;
	
	public SequenceBundlesAlignmentViewManager(JSequenceBundle bv, MultipleAlignmentPanelExtension ap) {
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
		
	}
	
	private void matchAlignmentPanelSliderPosition() {
        JSplitPane split = alignmentPanel.getSplitPane();
        int offsetX = split.getDividerLocation() + split.getDividerSize();        
        bundlesView.setBundleIndent(offsetX);
    }

	public void setAlignment(MultipleAlignment alignment) {
		alignmentPanel.setAlignment(alignment);
		alignmentPanel.validate();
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
