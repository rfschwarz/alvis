/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import alvis.Alvis;
import alvis.AlvisDataModel;
import alvis.algorithms.JBlasClusterableAdapter;
import alvis.algorithms.SpectralClustering;
import alvis.algorithms.SpectralClustering.SpectralClusteringTask;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.gui.dialog.DialogFactory;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import com.stromberglabs.cluster.Cluster;
import com.stromberglabs.cluster.Clusterable;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import org.jblas.DoubleMatrix;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionGroupsAutoAssign extends AbstractAction implements PropertyChangeListener{
	SpectralClustering specc=null;
	DefaultProgressable p;
	public ActionGroupsAutoAssign() {
		super("Auto assign...");
		Alvis.getInstance().getDataModel().addPropertyChangeListener(AlvisDataModel.PROPERTY_FISHER_KERNEL, this);
		setEnabled(Alvis.getInstance().getDataModel().getFisherKernel()!=null);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (specc==null){
			DoubleMatrix K=Alvis.getInstance().getDataModel().getFisherKernel();
			if (K==null) {
				DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), "No Fisher kernel found!", "Sorry");
				return;
			}
			specc = new SpectralClustering(K, 2);
		}
		
		p = new DefaultProgressable("Clustering...", true);
		Alvis.getInstance().getMainFrame().addProgressable(p);
		p.setState(Progressable.STATE_RUNNING);
		final Cluster[] result;
		final SpectralClusteringTask task = specc.createTask();
		task.addPropertyChangeListener(new PropertyChangeListener() {
			@Override
			public void propertyChange(PropertyChangeEvent evt) {
				if (evt.getPropertyName().equals("state")){
					if (evt.getNewValue()==SwingWorker.StateValue.DONE) {
						try {
							Cluster[] result=task.get();
							processResults(result);
						} catch (InterruptedException | ExecutionException ex) {
							DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), ex.getMessage(), "Error");
						}
						cleanUp();
					}
				}
			}
		});
		task.execute();
	}

	private void processResults(Cluster[] result){
		MapListenerDecorator<Sequence, Integer> groups = MapListenerDecorator.getInstance(Alvis.getInstance().getDataModel().getSequenceGroups());
		MultipleAlignment alignment = Alvis.getInstance().getDataModel().getAlignment();
		
		groups.setValueIsAdjusting(true);
		for (int group=0;group<result.length;group++){
			List<Clusterable> groupMembers = result[group].getItems();
			for (int i=0;i<groupMembers.size();i++){
				JBlasClusterableAdapter.DoubleClusterable member = (JBlasClusterableAdapter.DoubleClusterable)groupMembers.get(i);
				int seqid = member.getIndex();
				Sequence seq = alignment.getSequence(seqid);
				groups.put(seq, group+1);

			}
		}
		groups.setValueIsAdjusting(false);
	}

	private void cleanUp() {
		p.setState(Progressable.STATE_IDLE);
		Alvis.getInstance().getMainFrame().removeProgressable(p);
	}
	
	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		setEnabled(evt.getNewValue()!=null);
		specc=null;
	}
}
