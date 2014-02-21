/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import alvis.algorithms.HMMFisherScoresTask;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public final class AlvisDataLogic implements PropertyChangeListener{
	private Alvis alvis;
	
	/**
	 *
	 * @param alvis
	 */
	public AlvisDataLogic(Alvis alvis) {
		this.alvis = alvis;
		alvis.getDataModel().addPropertyChangeListener(this);
	}

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (evt.getPropertyName().equals(AlvisDataModel.PROPERTY_ALIGNMENT)) {
			alignmentChanged();
		}
	}

	private void alignmentChanged() {
		if (alvis.getDataModel().getBjAlignment()!=null) {
			trainHMMAndComputeFisherScores();
		}
		alvis.getDataModel().getSequenceGroups().clear();
	}
	

	public void trainHMMAndComputeFisherScores() {
		final HMMFisherScoresTask worker = new HMMFisherScoresTask(alvis.getDataModel());
		alvis.getMainFrame().addProgressable(worker.getProgressable());
		worker.execute();
	}
}
