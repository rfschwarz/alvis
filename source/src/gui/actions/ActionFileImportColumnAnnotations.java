/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import com.general.gui.dialog.DialogFactory;
import gui.sequencebundle.JSequenceBundle;
import java.awt.event.ActionEvent;
import java.io.File;
import javax.swing.AbstractAction;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class ActionFileImportColumnAnnotations extends AbstractAction{
	private final JSequenceBundle bundle;
	public ActionFileImportColumnAnnotations(JSequenceBundle bundle) {
		super("Import column annotations...");
		this.bundle=bundle;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		File file = DialogFactory.showSingleFileOpenDialog();
		if (file!=null){
			// do your stuff
			bundle.setColumnAnnotation(null);
		}
	}
}
