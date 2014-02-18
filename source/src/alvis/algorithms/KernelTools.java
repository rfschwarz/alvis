/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis.algorithms;

import org.jblas.DoubleMatrix;
import org.jblas.MatrixFunctions;


/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class KernelTools {
	
	public static DoubleMatrix normalize(DoubleMatrix K) {
		DoubleMatrix diag = K.diag();
		MatrixFunctions.sqrti(diag);
		JBlasTools.apply(diag, JBlasTools.fInv);
		DoubleMatrix D = DoubleMatrix.diag(diag);
		DoubleMatrix result = D.mmul(K).mmul(D);
		return result;
	}
}
