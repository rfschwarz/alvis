/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import gui.sequencebundle.JSequenceBundle;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JCheckBoxMenuItem;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionBundleShowConsensus extends AbstractAction{
	private final JSequenceBundle bundle;
	public ActionBundleShowConsensus(JSequenceBundle bundle){
		super("Show consensus");
		this.bundle=bundle;
	}
			
	@Override
	public void actionPerformed(ActionEvent e) {
		boolean show=true;
		if (e.getSource() instanceof JCheckBoxMenuItem) {
			JCheckBoxMenuItem mnu = (JCheckBoxMenuItem)e.getSource();
			show = mnu.isSelected();
		}
		if (bundle!=null){
			bundle.setShowingConsensus(show);
		}
	}
	
}
