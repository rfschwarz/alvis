/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle.actions;

import gui.sequencebundle.JSequenceBundle;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionBundleShowSelection extends AbstractAction{
	private final JSequenceBundle bundle;
	public ActionBundleShowSelection(JSequenceBundle bundle){
		super("Show selection");
		this.bundle=bundle;
		putValue(SELECTED_KEY, bundle.getBundleConfig().isShowSelection());
	}
			
	@Override
	public void actionPerformed(ActionEvent e) {
		boolean show=true;
		if (e.getSource() instanceof AbstractButton) {
			AbstractButton mnu = (AbstractButton)e.getSource();
			show = mnu.isSelected();
		}
		if (bundle!=null){
			bundle.getBundleConfig().setShowSelection(show);
		}
	}
	
}
