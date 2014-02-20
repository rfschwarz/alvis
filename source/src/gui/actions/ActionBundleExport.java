/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.AlvisDataModel;
import com.general.gui.dialog.DialogFactory;
import gui.GUIConstants;
import gui.sequencebundle.JSequenceBundle;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.filechooser.FileFilter;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionBundleExport extends AbstractAction implements PropertyChangeListener{
	JSequenceBundle sequenceBundle;
	private AlvisDataModel dataModel;
	
	public ActionBundleExport(AlvisDataModel dataModel) {
		this(dataModel, null);
	}
	
	public ActionBundleExport(AlvisDataModel dataModel, JSequenceBundle jsb) {
		super("Export as PNG...");
		this.sequenceBundle=jsb;
		this.dataModel = dataModel;
		this.dataModel.addPropertyChangeListener(AlvisDataModel.PROPERTY_ALIGNMENT, this);
		setEnabled(this.dataModel.getAlignment()!=null);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		File file = DialogFactory.showFileSaveDialog(new FileFilter[] {GUIConstants.PNG_FILE_FILTER});
		if (file!=null) {
			try {
				ImageIO.write(sequenceBundle.getSequenceBundleImage(), "png", file);
			} catch (IOException ex) {
				DialogFactory.showErrorMessage(ex.getMessage(), "Error saving PNG:");
			}
		}
	}

	/**
	 * @return the sequenceBundle
	 */
	public JSequenceBundle getSequenceBundle() {
		return sequenceBundle;
	}

	/**
	 * @param sequenceBundle the sequenceBundle to set
	 */
	public void setSequenceBundle(JSequenceBundle sequenceBundle) {
		this.sequenceBundle = sequenceBundle;
		setEnabled(this.sequenceBundle!=null);		
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		setEnabled(dataModel.getAlignment()!=null);
	}
	
}
