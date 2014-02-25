/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.AlvisDataModel;
import alvis.algorithm.SortSequencesTask;
import alvis.algorithm.comparison.SequenceComparatorByGroup;
import alvis.algorithm.comparison.SequenceComparatorByName;
import com.general.gui.dialog.DialogFactory;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Comparator;
import java.util.concurrent.ExecutionException;
import javax.swing.AbstractAction;
import javax.swing.JOptionPane;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class ActionEditSortSequences extends AbstractAction implements PropertyChangeListener{
	private final AlvisDataModel dataModel;
	public ActionEditSortSequences(AlvisDataModel dataModel) {
		super("Sort sequences...");
		this.dataModel = dataModel;
		this.dataModel.addPropertyChangeListener(AlvisDataModel.PROPERTY_ALIGNMENT, this);
		setEnabled(this.dataModel.getAlignment()!=null);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Comparator[] comparators = new Comparator[] { new SequenceComparatorByName(), new SequenceComparatorByGroup(dataModel.getSequenceGroups()) };
		Comparator chosenComparator = (Comparator) DialogFactory.showInputDialog("Select sequence ordering:", "Order sequences", comparators, comparators[0]);
		if (chosenComparator!=null) {
			final SortSequencesTask task = new SortSequencesTask(dataModel, chosenComparator);
			task.addPropertyChangeListener(new PropertyChangeListener() {
				@Override
				public void propertyChange(PropertyChangeEvent evt) {
					processResult(task);
				}
			});
//			task.execute();
			task.doit();
		}
	}

	private void processResult(SortSequencesTask task){
		try {
			task.get();
		} catch (InterruptedException | ExecutionException ex) {
			DialogFactory.showErrorMessage(ex.getMessage(), "Error:");
		}
	}
	
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		setEnabled(this.dataModel.getAlignment()!=null);
	}
}
