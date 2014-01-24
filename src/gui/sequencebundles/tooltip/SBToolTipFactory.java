/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles.tooltip;

import gui.sequencebundles.SequenceBundlesView;
import gui.sequencebundles.event.GridPoint;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author rfs
 */
public class SBToolTipFactory {

	private SBToolTipFactory(){}
	
	public static SBToolTipPanel createToolTipPanel(SequenceBundlesView view, GridPoint position){
		if (position.isWithinGridPoint()) {
			return createGridCellToolTipPanel(view);
		} else if (position.isColHeader()) {
			return createColHeaderToolTipPanel(view);
		} else {
			return null;
		}
	}
	
	public static SBToolTipPanel createGridCellToolTipPanel(SequenceBundlesView view) {
		return new GridCellToolTipPanel(view);
	}

	public static SBToolTipPanel createColHeaderToolTipPanel(SequenceBundlesView view) {
		return new ColHeaderToolTipPanel(view);
	}
	
	public static SBToolTipPanel createEmptyPanel(){
		return new SBToolTipPanel(null) {	
			@Override
			public void updateView() {}
		};
	}
}
