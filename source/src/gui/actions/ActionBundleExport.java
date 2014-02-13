/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.Alvis;
import com.general.gui.dialog.DialogFactory;
import gui.GUIConstants;
import gui.sequencebundle.JSequenceBundle;
import java.awt.event.ActionEvent;
import java.awt.image.renderable.ParameterBlock;
import java.io.File;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.ImageIO;
import javax.media.jai.JAI;
import javax.media.jai.RenderedOp;
import javax.media.jai.util.ImagingListener;
import javax.swing.AbstractAction;
import javax.swing.filechooser.FileFilter;

/**
 *
 * @author rfs
 */
public class ActionBundleExport extends AbstractAction{
	JSequenceBundle sequenceBundle;
	
	public ActionBundleExport() {
		this(null);
	}
	
	public ActionBundleExport(JSequenceBundle jsb) {
		super("Export as PNG...");
		this.sequenceBundle=jsb;
		setEnabled(this.sequenceBundle!=null);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		File file = DialogFactory.showFileSaveDialog(Alvis.getInstance().getMainFrame(), new FileFilter[] {GUIConstants.PNG_FILE_FILTER});
		if (file!=null) {
			try {
				ImageIO.write(sequenceBundle.getSequenceBundleImage(), "png", file);
			} catch (IOException ex) {
				DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), ex.getMessage(), "Error saving PNG:");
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
	
}
