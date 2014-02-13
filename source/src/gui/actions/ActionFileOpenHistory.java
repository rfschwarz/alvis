/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.Alvis;
import alvis.AlvisDataModel;
import com.general.gui.dialog.DialogFactory;
import com.general.gui.fileHistory.FileHistoryAction;
import java.awt.event.ActionEvent;
import java.io.IOException;

/**
 *
 * @author rfs
 */
public class ActionFileOpenHistory extends FileHistoryAction{

	public ActionFileOpenHistory(int historyIndex) {
		super(historyIndex);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (getFile()==null) return;
		
		try {
			AlvisDataModel loadedModel = AlvisDataModel.load(getFile());
			Alvis.getInstance().setDataModel(loadedModel);
		} catch (IOException | ClassNotFoundException ex) {
			DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), ex.getMessage(), "File save error:");
		}
	}
	
}
