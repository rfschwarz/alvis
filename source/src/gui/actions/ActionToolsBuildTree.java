/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.AlvisDataModel;
import alvis.algorithms.BuildTreeTask;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.AbstractAction;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class ActionToolsBuildTree extends AbstractAction implements PropertyChangeListener{
	private final AlvisDataModel dataModel;
	public ActionToolsBuildTree(AlvisDataModel dataModel) {
		super("Build tree...");
		this.dataModel=dataModel;
		this.dataModel.addPropertyChangeListener(AlvisDataModel.PROPERTY_FISHER_KERNEL, this);
		setEnabled(this.dataModel.getFisherKernel()!=null);
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		BuildTreeTask task = new BuildTreeTask(dataModel);
		task.execute();
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		setEnabled(evt.getNewValue()!=null);
	}
	
}
