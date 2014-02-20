/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.Alvis;
import alvis.AlvisDataModel;
import com.general.gui.dialog.DialogFactory;
import gui.ColorOptionsPanel;
import gui.sequencebundle.SequenceBundleColorModel;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionOptionsColors extends AbstractAction{
	private AlvisDataModel dataModel;
	public ActionOptionsColors(AlvisDataModel dataModel) {
		super("Colors...");
		this.dataModel = dataModel;
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		ColorOptionsPanel cop = new ColorOptionsPanel(dataModel.getColorModel());
		if (DialogFactory.showModalOKCancelDialog(cop)) {
			SequenceBundleColorModel model = cop.getModel();
			dataModel.setColorModel(model);
		}

	}
	
	
}
