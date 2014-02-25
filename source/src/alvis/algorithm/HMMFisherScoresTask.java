/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis.algorithm;


import alvis.AlvisDataModel;
import alvis.algorithm.HMMFisherScoresTask.HMMFisherScoresTaskResults;
import cama.BioJavaHelper;
import com.general.gui.dialog.DialogFactory;
import com.general.gui.progress.DefaultProgressable;
import com.general.gui.progress.Progressable;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CancellationException;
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
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
	public class HMMFisherScoresTask extends SwingWorker<HMMFisherScoresTaskResults, Integer> {
		private final AlvisDataModel dataModel;

		public class HMMFisherScoresTaskResults {
			public ProfileHMM pHMM;
			public FisherScoring.FisherScoresMatrix fisherScores;
			public DoubleMatrix fisherKernel;
			public DoubleMatrix[] svd;
		}
		
		final DefaultProgressable progressable;
		
		public HMMFisherScoresTask(AlvisDataModel dataModel) {
			this.dataModel=dataModel;
			progressable = new DefaultProgressable(this, "Training ProfileHMM", false);
			progressable.setState(Progressable.STATE_RUNNING);			
			progressable.setMinimum(0);
			progressable.setMaximum(dataModel.getAlignment().getSequenceCount()-1);
		}
		
		@Override
		protected HMMFisherScoresTaskResults doInBackground() throws Exception {
			HMMFisherScoresTaskResults results = new HMMFisherScoresTaskResults();
			MultipleAlignment alignment = dataModel.getAlignment();
//			Alignment bjAlignment = dataModel.getBjAlignment();
			int nSequences = alignment.getSequenceCount();
			if (nSequences==0) return null;
			FiniteAlphabet alphabet = BioJavaHelper.convertAlphabet(alignment.getAlphabet());
			Alignment bjAlignment = BioJavaHelper.convertAlignment(alignment);
			results.pHMM = ProfileHMMTools.createProfile(bjAlignment, 0.51, 1);
			FisherScoring fs = new FisherScoring(results.pHMM, alphabet, FisherScoring.createFisherScoringParameters(new FisherScoring.LogStrategyFast()));
			FisherScoring.FisherScoresMatrix fisherScores = fs.createFisherScoresMatrix(dataModel.getAlignment().getSequenceCount());
			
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
			try {
				HMMFisherScoresTaskResults results = get();
				dataModel.setFisherScores(results.fisherScores);
				dataModel.setProfileHMM(results.pHMM);
				dataModel.setFisherKernel(results.fisherKernel);
				dataModel.setFisherKernelSVD(results.svd);
			} catch (InterruptedException | ExecutionException ex) {
				DialogFactory.showErrorMessage(ex.getMessage(), "Error");
			} catch (CancellationException ex) { // user cancelled
				dataModel.setFisherScores(null);
				dataModel.setProfileHMM(null);
				dataModel.setFisherKernel(null);
				dataModel.setFisherKernelSVD(null);
			}
		}

		/**
		 * @return the progressable
		 */
		public DefaultProgressable getProgressable() {
			return progressable;
		}
		
	}
