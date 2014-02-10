/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package actions;

import alvis.Alvis;
import alvis.AlvisDataModel;
import com.general.gui.dialog.DialogFactory;
import gui.GUIConstants;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import javax.swing.AbstractAction;
import static javax.swing.Action.ACCELERATOR_KEY;
import javax.swing.KeyStroke;
import javax.swing.filechooser.FileFilter;

/**
 *
 * @author rfs
 */
public class ActionFileOpen extends AbstractAction{
	public ActionFileOpen() {
		super("Open...");
		putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));		
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		File chosenFile = DialogFactory.showSingleFileOpenDialog(Alvis.getInstance().getMainFrame(), new FileFilter[] {GUIConstants.ALVIS_FILE_FILTER});
		if (chosenFile!=null) {
			try {
				FileInputStream fis = new FileInputStream(chosenFile);
				ObjectInputStream ois = new ObjectInputStream(fis);
				AlvisDataModel loadedModel = (AlvisDataModel)ois.readObject();
				Alvis.getInstance().setDataModel(loadedModel);
				ois.close();
			} catch (IOException | ClassNotFoundException ex) {
				DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), ex.getMessage(), "File save error:");
			}
		}


	}
	
}
