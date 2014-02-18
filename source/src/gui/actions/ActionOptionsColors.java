/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.Alvis;
import com.general.gui.dialog.DialogFactory;
import gui.ColorOptionsPanel;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionOptionsColors extends AbstractAction{
	public ActionOptionsColors() {
		super("Colors...");
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		DialogFactory.showModalOKCancelDialog(new ColorOptionsPanel(Alvis.getInstance().getDataModel().getColorModel()), Alvis.getInstance().getMainFrame());
	}
	
	
}
