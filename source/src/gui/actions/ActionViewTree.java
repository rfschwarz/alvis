/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JCheckBoxMenuItem;
import org.phylowidget.alvis.PhyloWidgetManager;
import org.phylowidget.alvis.PhyloWidgetWrapper;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionViewTree extends AbstractAction{
	PhyloWidgetWrapper phyloWidget;
	
	public ActionViewTree() {
		super("Tree");
		putValue(SELECTED_KEY, phyloWidget!=null && phyloWidget.isVisible());
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		if (phyloWidget==null){
			phyloWidget = PhyloWidgetManager.getPhyloWidgetWrapper();
		}
		boolean show=true;
		if (e.getSource() instanceof JCheckBoxMenuItem) {
			JCheckBoxMenuItem mnu = (JCheckBoxMenuItem)e.getSource();
			show = mnu.isSelected();
		}
		phyloWidget.setVisible(show);
	}
	
}
