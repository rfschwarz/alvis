/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import alvis.Alvis;
import alvis.algorithms.ColtClusterableAdapter;
import alvis.algorithms.KernelTools;
import alvis.algorithms.MyDenseDoubleEigenvalueDecomposition;
import alvis.algorithms.SpectralClusterer;
import cern.colt.matrix.tdouble.DoubleFactory1D;
import cern.colt.matrix.tdouble.DoubleFactory2D;
import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.DenseDoubleAlgebra;
import cern.colt.matrix.tdouble.algo.decomposition.DenseDoubleEigenvalueDecomposition;
import cern.colt.matrix.tdouble.algo.decomposition.DenseDoubleSingularValueDecomposition;
import cern.jet.math.tdouble.DoubleFunctions;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.gui.dialog.DialogFactory;
import com.general.utils.GeneralUtils;
import com.stromberglabs.cluster.Cluster;
import com.stromberglabs.cluster.Clusterable;
import com.stromberglabs.cluster.KMeansClusterer;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.util.List;

/**
 *
 * @author rfs
 */
public class ActionGroupsAutoAssign extends AbstractAction{
	public ActionGroupsAutoAssign() {
		super("Auto assign...");
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		DoubleMatrix2D K=Alvis.getInstance().getDataModel().getFisherKernel();
//		String text=com.general.utils.IOUtils.matrixToCSV(K, null, null);
		if (K==null) {
			DialogFactory.showErrorMessage(Alvis.getInstance().getMainFrame(), "No Fisher kernel found!", "Sorry");
			return;
		}
		
		/* rcode for specc:
		d <- 1/sqrt(rowSums(x))
	   l <- d * x %*% diag(d)
	   xi <- eigen(l)$vectors[,1:nc]
	   yi <- xi/sqrt(rowSums(xi^2))
	   res <- kmeans(yi, centers, iterations)
		*/
		int nclusters=2;
		DenseDoubleAlgebra algebra = new DenseDoubleAlgebra();
		DoubleMatrix1D allOnes = DoubleFactory1D.dense.make(K.columns(), 1);
		DoubleMatrix1D d = algebra.mult(K, allOnes);
		// some row sum are < 0, shouldn't be afaik
		d.assign(DoubleFunctions.max(0.1));
		d.assign(DoubleFunctions.sqrt);
		d.assign(DoubleFunctions.inv);
		DoubleMatrix2D D = DoubleFactory2D.dense.diagonal(d);
		DoubleMatrix2D L = algebra.mult(D, algebra.mult(K, D));
		MyDenseDoubleEigenvalueDecomposition eig = new MyDenseDoubleEigenvalueDecomposition(L);
//		MyDenseDoubleEigenvalueDecomposition eig2 = new MyDenseDoubleEigenvalueDecomposition(K);
		DoubleMatrix2D V = eig.getV().viewColumnFlip();
//		DenseDoubleSingularValueDecomposition svd = Alvis.getInstance().getDataModel().getFisherKernelSVD();
//		DoubleMatrix2D V = algebra.mult(D, svd.getU());
		int[] allrows = GeneralUtils.range(0, V.rows());
		int[] selcols = GeneralUtils.range(0, nclusters);
		DoubleMatrix2D Xi = V.viewSelection(allrows, selcols);
		Xi.assign(DoubleFunctions.square);
		allOnes = DoubleFactory1D.dense.make(Xi.columns(), 1);
		DoubleMatrix1D tmp = algebra.mult(Xi, allOnes);
		tmp.assign(DoubleFunctions.sqrt);
		tmp.assign(DoubleFunctions.inv);
		DoubleMatrix2D Yi = algebra.mult(DoubleFactory2D.dense.diagonal(tmp), Xi);
		
		
		List<Clusterable> c = new ColtClusterableAdapter(Yi);
		KMeansClusterer kmeans = new KMeansClusterer();
		Cluster[] result = kmeans.cluster(c, nclusters);
		MapListenerDecorator<Sequence, Integer> groups = MapListenerDecorator.getInstance(Alvis.getInstance().getDataModel().getSequenceGroups());
		MultipleAlignment alignment = Alvis.getInstance().getDataModel().getAlignment();
		groups.setValueIsAdjusting(true);
		for (int group=0;group<result.length;group++){
			List<Clusterable> groupMembers = result[group].getItems();
			for (int i=0;i<groupMembers.size();i++){
				ColtClusterableAdapter.Double2DClusterable member = (ColtClusterableAdapter.Double2DClusterable)groupMembers.get(i);
				int seqid = member.getIndex();
				Sequence seq = alignment.getSequence(seqid);
				groups.put(seq, group+1);

			}
		}
		groups.setValueIsAdjusting(false);
	}
}
