/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles.tooltip;

import gui.sequencebundles.SequenceBundlesPanel;
import gui.sequencebundles.event.GridPoint;

/**
 *
 * @author rfs
 */
public class SBToolTipFactory {

	private SBToolTipFactory(){}
	
	public static SBToolTipPanel createToolTipPanel(SequenceBundlesPanel view, GridPoint position){
		if (position.isWithinGridPoint()) {
			return createGridCellToolTipPanel(view);
		} else if (position.isColHeader()) {
			return createColHeaderToolTipPanel(view);
		} else {
			return null;
		}
	}
	
	public static SBToolTipPanel createGridCellToolTipPanel(SequenceBundlesPanel view) {
		return new GridCellToolTipPanel(view);
	}

	public static SBToolTipPanel createColHeaderToolTipPanel(SequenceBundlesPanel view) {
		return new ColHeaderToolTipPanel(view);
	}
	
	public static SBToolTipPanel createEmptyPanel(){
		return new SBToolTipPanel(null) {	
			@Override
			public void updateView() {}
		};
	}
}
