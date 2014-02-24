/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis.algorithm;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import javax.swing.SwingWorker;
import org.jblas.DoubleMatrix;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class AlignmentKernelTask extends SwingWorker<DoubleMatrix, Integer>{
	private MultipleAlignment alignment;
	public AlignmentKernelTask(MultipleAlignment alignment){
		this.alignment = alignment;
	}
	
	@Override
	protected DoubleMatrix doInBackground() throws Exception {
		DoubleMatrix K = new DoubleMatrix(alignment.rows(), alignment.rows());
		for (int i=0;i<alignment.rows();i++){
			for (int j=0;j<=i;j++){
				K.put(i, j, alignmentScore(i,j));
			}
		}
	return K;
	}

	private double alignmentScore(int i, int j) {
		return 0.0;
	}
	
}
