/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import gui.AlvisResources;
import gui.sequencebundle.JSequenceBundle;
import java.awt.Color;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import static javax.swing.Action.SMALL_ICON;
import javax.swing.JCheckBoxMenuItem;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionBundleShowGroup extends AbstractAction{
	private final JSequenceBundle bundle;
	private final int group;
	public ActionBundleShowGroup(JSequenceBundle bundle, int group, Color color){
		super(String.valueOf(group+1));
		this.bundle=bundle;
		this.group = group;
		putValue(SMALL_ICON, AlvisResources.createColoredSquare(12, color));
		putValue(SELECTED_KEY, bundle.isShowingGroup(group));
	}
			
	@Override
	public void actionPerformed(ActionEvent e) {
		boolean show=true;
		if (e.getSource() instanceof AbstractButton) {
			AbstractButton mnu = (AbstractButton)e.getSource();
			show = mnu.isSelected();
		}
		if (bundle!=null){
			bundle.setShowingGroup(group, show);
		}
	}
	
}
