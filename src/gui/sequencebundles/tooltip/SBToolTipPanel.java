/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles.tooltip;

import gui.sequencebundles.SequenceBundlesView;
import gui.sequencebundles.event.GridPoint;
import java.awt.BorderLayout;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 *
 * @author rfs
 */
public abstract class SBToolTipPanel extends JPanel {
	protected static final Color BACKGROUND_COLOR1 = new Color(255, 255, 255, 100);
	protected static final Color BACKGROUND_COLOR2 = new Color(194, 224, 255, 200); //Color(44,127,184,100);
	protected static final Color BORDER_COLOR = new Color(100, 110, 182, 255);
	protected final SequenceBundlesView view;

	public SBToolTipPanel(SequenceBundlesView view) {
		this.view = view;
		this.setOpaque(true);
		this.setLayout(new BorderLayout());
		this.setBackground(new Color(0,0,0,0));
		this.setBorder(null);
	}

	public abstract void updateView();

}
