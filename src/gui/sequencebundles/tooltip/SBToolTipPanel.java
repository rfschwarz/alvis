/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles.tooltip;

import gui.sequencebundles.JSequenceBundle;
import gui.sequencebundles.SequenceBundlesPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.JPanel;

/**
 *
 * @author rfs
 */
public abstract class SBToolTipPanel extends JPanel {
	protected final JSequenceBundle view;

	public SBToolTipPanel(JSequenceBundle view) {
		this.view = view;
		this.setOpaque(true);
		this.setLayout(new BorderLayout());
		this.setBackground(new Color(0,0,0,0));
		this.setBorder(null);
	}

	public abstract void updateView();

}
