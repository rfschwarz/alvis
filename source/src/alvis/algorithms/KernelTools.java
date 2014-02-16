/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis.algorithms;

import cern.colt.matrix.tdouble.DoubleFactory2D;
import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.DenseDoubleAlgebra;
import cern.jet.math.tdouble.DoubleFunctions;

/**
 *
 * @author rfs
 */
public class KernelTools {
	private static final DenseDoubleAlgebra algebra = new DenseDoubleAlgebra();
	private static final DoubleFactory2D F2D = DoubleFactory2D.dense;
	
	public static DoubleMatrix2D normalize(DoubleMatrix2D K) {
		DoubleMatrix1D diag = F2D.diagonal(K);
		diag.assign(DoubleFunctions.sqrt);
		diag.assign(DoubleFunctions.inv);
		DoubleMatrix2D D = F2D.diagonal(diag);
		DoubleMatrix2D result = algebra.mult(algebra.mult(D, K), D);
		return result;
	}
}
