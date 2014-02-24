/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.AlvisDataModel;
import alvis.algorithm.comparison.SequenceComparatorByGroup;
import alvis.algorithm.comparison.SequenceComparatorByName;
import com.general.gui.dialog.DialogFactory;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Comparator;
import javax.swing.AbstractAction;
import javax.swing.JOptionPane;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class ActionToolsSortSequences extends AbstractAction implements PropertyChangeListener{
	private final AlvisDataModel dataModel;
	public ActionToolsSortSequences(AlvisDataModel dataModel) {
		super("Sort sequences...");
		this.dataModel = dataModel;
		this.dataModel.addPropertyChangeListener(AlvisDataModel.PROPERTY_ALIGNMENT, this);
		setEnabled(this.dataModel.getAlignment()!=null);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Comparator[] comparators = new Comparator[] { new SequenceComparatorByName(), new SequenceComparatorByGroup(dataModel.getSequenceGroups()) };
		int answer = JOptionPane.showOptionDialog(DialogFactory.getDefaultComponent(), "Choose sorting order:", "Sort sequences:", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE, null, comparators, comparators[0]);
		if (answer == JOptionPane.OK_OPTION) {
			throw new UnsupportedOperationException("not there yet");
		}
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
	}
}
