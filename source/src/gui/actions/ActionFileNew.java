/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.Alvis;
import alvis.AlvisDataModel;
import com.general.gui.dialog.DialogFactory;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;

/**
 *
 * @author Roland Schwarz (roland@schwarzlab.de)
 */
public class ActionFileNew extends AbstractAction{
	private Alvis alvis;
	public ActionFileNew(Alvis alvis) {
		super("New");
		this.alvis = alvis;
		putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (DialogFactory.showConfirmDialog("Are you sure you want to close this project?\nUnsaved changes will be lost.")) {
			alvis.setDataModel(new AlvisDataModel());
		}
	}
	
}
