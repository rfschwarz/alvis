/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import alvis.algorithm.HMMFisherScoresTask;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import org.phylowidget.tree.TreeIO;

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
		} else if (evt.getPropertyName().equals(AlvisDataModel.PROPERTY_TREE)) {
			treeChanged();
		} 
	}

	private void alignmentChanged() {
		if (alvis.getDataModel().getAlignment()!=null) {
			trainHMMAndComputeFisherScores();
		}
		alvis.getDataModel().getSequenceGroups().clear();
	}
	
	private void treeChanged() {
		String treeString;
		if (alvis.getDataModel().getTree()!=null) {
			TreeIO.TreeOutputConfig config = new TreeIO.TreeOutputConfig();
			config.outputNHX=false;
			config.scrapeNaughtyChars=false;
			treeString = TreeIO.createNewickString(alvis.getDataModel().getTree(), config);
		} else {
			treeString=null;
		}
		alvis.getDataModel().setTreeString(treeString);
	}

	public void trainHMMAndComputeFisherScores() {
		final HMMFisherScoresTask worker = new HMMFisherScoresTask(alvis.getDataModel());
		alvis.getMainFrame().addProgressable(worker.getProgressable());
		worker.execute();
	}

}
