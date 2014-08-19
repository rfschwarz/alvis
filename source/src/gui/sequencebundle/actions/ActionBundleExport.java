/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle.actions;

import com.general.gui.dialog.DialogFactory;
import gui.GUIConstants;
import gui.sequencebundle.JSequenceBundle;
import gui.sequencebundle.SequenceBundleRenderer;
import gui.sequencebundle.SequenceBundleRendererAdapter;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import javax.swing.AbstractAction;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileFilter;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionBundleExport extends AbstractAction implements PropertyChangeListener{
	JSequenceBundle sequenceBundle;
	
	public ActionBundleExport(JSequenceBundle jsb) {
		super("Export as PNG...");
		this.sequenceBundle=jsb;
		this.sequenceBundle.addPropertyChangeListener(JSequenceBundle.PROP_ALIGNMENT, this);
		setEnabled(this.sequenceBundle.getAlignment()!=null);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		JPanel pan = new JPanel(new FlowLayout());
		SpinnerNumberModel spinmod = new SpinnerNumberModel(144, 20, 1200, 1);
		JSpinner spin = new JSpinner(spinmod);
		pan.add(new JLabel("DPI: "));
		pan.add(spin);
		JCheckBox chkSVG = new JCheckBox("render as SVG");
		pan.add(chkSVG);
		
		File file = DialogFactory.showFileSaveDialog(new FileFilter[] {GUIConstants.PNG_FILE_FILTER}, pan);
		if (file!=null) {
			int dpi = spinmod.getNumber().intValue();
			boolean svg = chkSVG.isSelected();
			if (svg) {
				sequenceBundle.renderSVGToFile(file, dpi);
			} else {
				sequenceBundle.renderPNGToFile(file, dpi);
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
		setEnabled(sequenceBundle.getAlignment()!=null);
	}
	
}
