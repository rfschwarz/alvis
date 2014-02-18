/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import alvis.algorithms.FisherScoring;
import cama.BioJavaHelper;
import alvis.algorithms.FisherScoring.FisherScoresMatrix;
import alvis.algorithms.KernelTools;
import alvis.algorithms.ProfileHMMTools;
import com.general.gui.dialog.DialogFactory;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import org.biojava.bio.alignment.Alignment;
import org.biojava.bio.dp.ProfileHMM;
import org.biojava.bio.symbol.FiniteAlphabet;
import org.biojava.bio.symbol.SimpleSymbolList;
import org.biojava.bio.symbol.SymbolList;
import org.jblas.DoubleMatrix;
import org.jblas.MatrixFunctions;
import org.jblas.Singular;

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
			HMMTask worker = new HMMTask();
			worker.execute();
		}
		alvis.getDataModel().getSequenceGroups().clear();
	}
	

	private class HMMTaskResults {
		public ProfileHMM pHMM;
		public FisherScoresMatrix fisherScores;
		public DoubleMatrix fisherKernel;
		public DoubleMatrix[] svd;
				
	}
	
	private class HMMTask extends SwingWorker<HMMTaskResults, Integer> {
		private final DefaultProgressable progressable;
		public HMMTask() {
			progressable = new DefaultProgressable(this, "Training ProfileHMM", false);
			alvis.getMainFrame().addProgressable(progressable);		
			progressable.setState(Progressable.STATE_RUNNING);			
			progressable.setMinimum(0);
			progressable.setMaximum(alvis.getDataModel().getAlignment().getSequenceCount()-1);
		}
		
		@Override
		protected HMMTaskResults doInBackground() throws Exception {
			HMMTaskResults results = new HMMTaskResults();
			MultipleAlignment alignment = alvis.getDataModel().getAlignment();
			Alignment bjAlignment = alvis.getDataModel().getBjAlignment();
			int nSequences = alignment.getSequenceCount();
			if (nSequences==0) return null;
			FiniteAlphabet alphabet = BioJavaHelper.convertAlphabet(alignment.getAlphabet());
			results.pHMM = ProfileHMMTools.createProfile(bjAlignment, 0.51, 1);
			FisherScoring fs = new FisherScoring(results.pHMM, alphabet, FisherScoring.createFisherScoringParameters(new FisherScoring.LogStrategyFast()));
			FisherScoresMatrix fisherScores = fs.createFisherScoresMatrix(alvis.getDataModel().getAlignment().getSequenceCount());
			
			for (int i=0;i<alignment.getSequenceCount();i++) {
				publish(i);
				Sequence sequence = alignment.getSequence(i);
				SymbolList ungappedSequence = new SimpleSymbolList(alphabet.getTokenization("token"), sequence.getSequence());
				fs.matchFisherVector(new SymbolList[]{ungappedSequence}, fisherScores, i);
			}
			SwingUtilities.invokeLater(new Runnable(){
				@Override
				public void run() {
					progressable.setStatusText("Computing Fisher kernel...");
					progressable.setIndeterminate(true);
				}
			});
			results.fisherScores = fisherScores;

			SwingUtilities.invokeLater(new Runnable(){
				@Override
				public void run() {
					progressable.setStatusText("SVD...");
				}
			});
			results.svd = Singular.sparseSVD(results.fisherScores);
			SwingUtilities.invokeLater(new Runnable(){
				@Override
				public void run() {
					progressable.setStatusText("Computing Fisher kernel...");
				}
			});
			double thresh=0.1;
			double[] search = new double[results.svd[1].length];
			for (int i=0;i<search.length;i++){
				search[i]=results.svd[1].get(search.length-i-1);
			}
			int index = Arrays.binarySearch(search, thresh);
			index = search.length-Math.abs(index);
						
			int[] selectedColumns = GeneralUtils.range(0, index+1);
			DoubleMatrix U = results.svd[0].getColumns(selectedColumns);
			DoubleMatrix S = DoubleMatrix.diag(results.svd[1].get(selectedColumns));
			MatrixFunctions.powi(S,2);
			results.fisherKernel = U.mmul(S).mmul(U.transpose());
			results.fisherKernel = KernelTools.normalize(results.fisherKernel);
			return results;
		}

		@Override
		protected void process(List<Integer> chunks) {
			if (chunks.size()>0){
				int last_i = chunks.get(chunks.size()-1);
				int first_i = chunks.get(0);
				if (first_i==0){
					progressable.setStatusText("Computing Fisher scores...");
				}
				progressable.setValue(last_i);
			}
		}


		@Override
		protected void done() {
			progressable.setState(Progressable.STATE_IDLE);
			alvis.getMainFrame().removeProgressable(progressable);
			try {
				HMMTaskResults results = get();
				alvis.getDataModel().setFisherScores(results.fisherScores);
				alvis.getDataModel().setProfileHMM(results.pHMM);
				alvis.getDataModel().setFisherKernel(results.fisherKernel);
				alvis.getDataModel().setFisherKernelSVD(results.svd);
			} catch (InterruptedException | ExecutionException ex) {
				DialogFactory.showErrorMessage(alvis.getMainFrame(), ex.getMessage(), "Error");
			}
		}
	}
}
