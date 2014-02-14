/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis;

import cama.BioJavaHelper;
import alvis.algorithms.FisherScoring;
import alvis.algorithms.ProfileHMMTools;
import cern.colt.matrix.tdouble.DoubleFactory2D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.DenseDoubleAlgebra;
import com.general.gui.dialog.DialogFactory;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingWorker;
import org.biojava.bio.alignment.Alignment;
import org.biojava.bio.dp.ProfileHMM;
import org.biojava.bio.symbol.AlphabetIndex;
import org.biojava.bio.symbol.AlphabetManager;
import org.biojava.bio.symbol.FiniteAlphabet;
import org.biojava.bio.symbol.SimpleSymbolList;
import org.biojava.bio.symbol.SymbolList;

/**
 *
 * @author rfs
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
		alignmentChanged();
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
	}
	

	private class HMMTaskResults {
		public ProfileHMM pHMM;
		public DoubleMatrix2D fisherScores;
		public DoubleMatrix2D fisherKernel;
	}
	
	private class HMMTask extends SwingWorker<HMMTaskResults, Integer> {
		private final DefaultProgressable progressable;
		public HMMTask() {
			progressable = new DefaultProgressable("Training ProfileHMM", false);
			alvis.getMainFrame().addProgressable(progressable);			
			progressable.setState(Progressable.STATE_RUNNING);			
			progressable.setMinimum(0);
			progressable.setMaximum(alvis.getDataModel().getAlignment().getSequenceCount()-1);
		}
		
		@Override
		protected HMMTaskResults doInBackground() throws Exception {
			HMMTaskResults results = new HMMTaskResults();
			Alignment bjAlignment = alvis.getDataModel().getBjAlignment();
			int nSequences = bjAlignment.getLabels().size();
			if (nSequences==0) return null;
			FiniteAlphabet alphabet = (FiniteAlphabet) bjAlignment.symbolListForLabel(bjAlignment.getLabels().get(0)).getAlphabet();
			AlphabetIndex index = BioJavaHelper.createNonatomicAlphabetIndex(alphabet);
			results.pHMM = ProfileHMMTools.createProfile(bjAlignment, 0.51, 1);
			FisherScoring fs = new FisherScoring(results.pHMM, index, FisherScoring.createFisherScoringParameters(new FisherScoring.LogStrategyFast()));
			DoubleMatrix2D fisherScores = DoubleFactory2D.dense.make(alvis.getDataModel().getAlignment().getSequenceCount(), fs.getFisherScoreDimensions());
			List<String> labels = bjAlignment.getLabels();
			for (int i=0;i<labels.size();i++) {
				publish(i);
				String label = labels.get(i);
				SymbolList sequence = bjAlignment.symbolListForLabel(label);
				SymbolList ungappedSequence = new SimpleSymbolList(sequence.getAlphabet().getTokenization("token"), sequence.seqString().replaceAll("-", ""));
				fs.matchFisherVector(new SymbolList[]{ungappedSequence}, fisherScores, i);
			}
			results.fisherScores = fisherScores;
			DenseDoubleAlgebra algebra = new DenseDoubleAlgebra();
			
			results.fisherKernel = algebra.mult(fisherScores, algebra.transpose(fisherScores));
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
				if(last_i==progressable.getMaximum()) {
					progressable.setStatusText("Computing Fisher kernel...");
					progressable.setIndeterminate(true);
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
			} catch (InterruptedException | ExecutionException ex) {
				DialogFactory.showErrorMessage(alvis.getMainFrame(), ex.getMessage(), "Error");
				ex.printStackTrace();
			}
		}
	}
}
