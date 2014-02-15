/*
 *    This program is free software; you can redistribute it and/or modify
 *    it under the terms of the GNU General Public License as published by
 *    the Free Software Foundation; either version 2 of the License, or
 *    (at your option) any later version.
 *
 *    This program is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *    GNU General Public License for more details.
 *
 *    You should have received a copy of the GNU General Public License
 *    along with this program; if not, write to the Free Software
 *    Foundation, Inc., 675 Mass Ave, Cambridge, MA 02139, USA.
 */

/*
 *    SpectralClusterer.java
 *    Copyright (C) 2010-2002 Luigi Dragone
 *
 */

package alvis.algorithms;




import cern.colt.list.tint.IntArrayList;
import cern.colt.map.tdouble.AbstractIntDoubleMap;
import cern.colt.map.tdouble.OpenIntDoubleHashMap;
import cern.colt.matrix.tdouble.DoubleFactory1D;
import cern.colt.matrix.tdouble.DoubleFactory2D;
import cern.colt.matrix.tdouble.DoubleMatrix1D;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import cern.colt.matrix.tdouble.algo.decomposition.DenseDoubleEigenvalueDecomposition;
import cern.jet.math.tdouble.DoubleFunctions;
import java.util.*;

/**
 * <p>
 * Spectral clusterer class. For more information see:
 * <ul>
 * <li>Shi, J., and J. Malik (1997) "Normalized Cuts and Image Segmentation", in
 * Proc. of IEEE Conf. on Comp. Vision and Pattern Recognition, Puerto Rico</li>
 * <li>Kannan, R., S. Vempala, and A. Vetta (2000) "On Clusterings - Good, Bad
 * and Spectral", Tech. Report, CS Dept., Yale University.</li>
 * <li>Ng, A. Y., M. I. Jordan, and Y. Weiss (2001) "On Spectral Clustering:
 * Analysis and an algorithm", in Advances in Neural Information Processing
 * Systems 14.</li>
 * </ul>
 * </p>
 * <p>
 * This implementation assumes that the data instances are points in an metric
 * space. The algorithm is based on the concept of similarity between points
 * instead of distance. Given two points <var>x</var> and <var>y</var> and their
 * distance <code>d(x, y)</code> (e.g. Euclidean), their similarity is defined
 * as <code>exp(- d(x, y)^2 / (2 * sigma^2))</code>, where <var>sigma</var> is a
 * scaling factor (its default value is 1.0).
 * </p>
 * <p>
 * There is a distance cut factor <var>r</var>, if the distance
 * <code>d(x, y)</code> between two points is greater than <var>r</var> then
 * their similarity is set to 0. This parameter combined with the use of sparse
 * matrices can improve the performances w.r.t. the memory usage.
 * </p>
 * <p>
 * To classify a new instance w.r.t. the partitions found this implementation
 * applies a naive min-distance algorithm that assigns the instance to the
 * cluster that contains the nearest point. Since the distance to similarity
 * function is bijective and monotone the nearest point is also the most similar
 * one.
 * </p>
 * <p>
 * Valid options are:
 * <ul>
 * <li>
 * 
 * <pre>
 * -A &lt;0-1&gt;
 * </pre>
 * 
 * Specifies the alpha star factor. The algorithm stops the recursive
 * partitioning when it does not find a cut that has a value below this factor.<br>
 * Use this argument to limit the number of clusters.</li>
 * <li>
 * 
 * <pre>
 * -S &lt;positive number&gt;
 * </pre>
 * 
 * Specifies the value of the scaling factor sigma.</li>
 * <li>
 * 
 * <pre>
 * -R &lt;-1 or a positive number&gt;
 * </pre>
 * 
 * Specifies the distance cut factor. -1 is equivalent to the positive infinity.
 * </li>
 * <li>
 * 
 * <pre>
 * -M
 * </pre>
 * 
 * Requires the use of sparse representation of similarity matrices.</li>
 * <li>
 * 
 * <pre>
 * -A &lt;classname and options&gt;
 * </pre>
 * 
 * Distance function to be used for instance comparison (default
 * <code>weka.core.EuclidianDistance</code>).</li>
 * </ul>
 * <p>
 * This implementation relies on the COLT numeric package for Java written by
 * Wolfgang Hoschek. For other information about COLT see <a
 * href="http://acs.lbl.gov/software/colt/">its home page</a>.
 * </p>
 * According to the license, the copyright notice is reported below:<br>
 * 
 * <pre>
 *   Written by Wolfgang Hoschek. Check the Colt home page for more info.
 *   Copyright &copy; 1999 CERN - European Organization for Nuclear Research.
 *   Permission to use, copy, modify, distribute and sell this software and
 *   its documentation for any purpose is hereby granted without fee,
 *   provided that the above copyright notice appear in all copies and that
 *   both that copyright notice and this permission notice appear in
 *   supporting documentation. CERN makes no representations about
 *   the suitability of this software for any purpose. It is provided &quot;as is&quot;
 *   without expressed or implied warranty.
 * </pre>
 * 
 * </p>
 * <p>
 * This software is issued under GNU General Public License.<br>
 * 
 * <pre>
 *    This program is free software; you can redistribute it and/or modify
 *    it under the terms of the GNU General Public License as published by
 *    the Free Software Foundation; either version 2 of the License, or
 *    (at your option) any later version.
 * 
 *    This program is distributed in the hope that it will be useful,
 *    but WITHOUT ANY WARRANTY; without even the implied warranty of
 *    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *    GNU General Public License for more details.
 * 
 *    You should have received a copy of the GNU General Public License
 *    along with this program; if not, write to the Free Software
 *    Foundation, Inc., 675 Mass Ave, Cambridge, MA 02139, USA.
 *</pre>
 * 
 * </p>
 * 
 * @author Luigi Dragone (<a
 *         href="mailto:luigi@luigidragone.com">luigi@luigidragone.com</a>)
 * @version 1.1
 * 
 * @see <a href="http://weka.sourceforge.net/doc.stable/">WEKA</a>
 * @see <a href="http://acs.lbl.gov/software/colt/">COLT</a>
 */
public class SpectralClusterer  {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	/**
	 * The class number of each point in the dataset
	 */
	protected int[] cluster;
	/**
	 * The number of different clusters found
	 */
	protected int numOfClusters = 0;
	/**
	 * The alpha star parameter value
	 */
	protected double alphaStar = 0.5;
	/**
	 * The distance cut factor
	 */
	protected double r = -1;
	/**
	 * The sigma scaling factor
	 */
	protected double sigma = 1.0;

	/**
	 * The using sparse matrix flag
	 */
	protected boolean useSparseMatrix = false;

	/**
	 * Merges two sets of points represented as integer vectors. The sets are
	 * not overlapped.
	 * 
	 * @param a
	 *            the first set of points
	 * @param b
	 *            the second set of points
	 * @return the union of the two sets
	 */
	protected int[] merge(final int[] a, final int[] b) {
		final int[] c = new int[a.length + b.length];
		System.arraycopy(a, 0, c, 0, a.length);
		System.arraycopy(b, 0, c, a.length, b.length);
		return c;
	}

	/**
	 * Computes the association degree between two partitions of a graph.<br>
	 * The association degree is defined as the sum of the weights of all the
	 * edges between points of the two partitions.
	 * 
	 * @param W
	 *            the weight matrix of the graph
	 * @param a
	 *            the points of the first partition
	 * @param b
	 *            the points of the second partition
	 * @return the association degree
	 */
	protected static double asso(final DoubleMatrix2D W, final int[] a,
			final int[] b) {
		return W.viewSelection(a, b).zSum();
	}

	/**
	 * Returns the normalized association degree between two partitions of a
	 * graph.
	 * 
	 * @param W
	 *            the weight matrix of the graph
	 * @param a
	 *            the points of the first partition
	 * @param b
	 *            the points of the second partition
	 * @return the normalized association degree
	 */
	protected double Nasso(final DoubleMatrix2D W, final int[] a, final int[] b) {
		return Nasso(W, a, b, merge(a, b));
	}

	/**
	 * Returns the normalized association degree between two partitions of a
	 * graph w.r.t. a given subgraph.
	 * 
	 * @param W
	 *            the weight matrix of the graph
	 * @param a
	 *            the points of the first partition
	 * @param b
	 *            the points of the second partition
	 * @param c
	 *            the points of the subgraph
	 * @return the normalized association degree
	 */
	protected double Nasso(final DoubleMatrix2D W, final int[] a,
			final int[] b, final int[] c) {
		return asso(W, a, a) / asso(W, a, c) + asso(W, b, b) / asso(W, b, c);
	}

	/**
	 * Returns the normalized dissimilarity degree (or cut) between two
	 * partitions of a graph.
	 * 
	 * @param W
	 *            the weight matrix of the graph
	 * @param a
	 *            the points of the first partition
	 * @param b
	 *            the points of the second partition
	 * @return the normalized cut
	 */
	protected double Ncut(final DoubleMatrix2D W, final int[] a, final int[] b) {
		return 2 - Nasso(W, a, b);
	}

	/**
	 * Returns the normalized dissimilarity degree (or cut) between two
	 * partitions of a graph w.r.t. a given subgraph.
	 * 
	 * @param W
	 *            the weight matrix of the graph
	 * @param a
	 *            the points of the first partition
	 * @param b
	 *            the points of the second partition
	 * @param c
	 *            the points of the subgraph.
	 * @return the normalized cut
	 */
	protected double Ncut(final DoubleMatrix2D W, final int[] a, final int[] b,
			final int[] c) {
		return 2 - Nasso(W, a, b, c);
	}

	/**
	 * Returns the best cut of a graph w.r.t. the degree of dissimilarity
	 * between points of different partitions and the degree of similarity
	 * between points of the same partition.
	 * 
	 * @param W
	 *            the weight matrix of the graph
	 * @return an array of two elements, each of these contains the points of a
	 *         partition
	 */
	protected int[][] bestCut(final DoubleMatrix2D W) {
		int n = W.columns();
		// Builds the diagonal matrices D and D^(-1/2) (represented as their
		// diagonals)
		final DoubleMatrix1D d = DoubleFactory1D.dense.make(n);
		final DoubleMatrix1D d_minus_1_2 = DoubleFactory1D.dense.make(n);
		for (int i = 0; i < n; i++) {
			double d_i = W.viewRow(i).zSum();
			d.set(i, d_i);
			d_minus_1_2.set(i, 1 / Math.sqrt(d_i));
		}
		final DoubleMatrix2D D = DoubleFactory2D.sparse.diagonal(d);
		final DoubleMatrix2D X = D.copy();
		// X = D^(-1/2) * (D - W) * D^(-1/2)
		X.assign(W, DoubleFunctions.minus);
		for (int i = 0; i < n; i++)
			for (int j = 0; j < n; j++)
				X.set(i, j, X.get(i, j) * d_minus_1_2.get(i)
						* d_minus_1_2.get(j));

		// Computes the eigenvalues and the eigenvectors of X
		final DenseDoubleEigenvalueDecomposition e = new DenseDoubleEigenvalueDecomposition(X);
		final DoubleMatrix1D lambda = e.getRealEigenvalues();
		// Selects the eigenvector z_2 associated with the second smallest
		// eigenvalue
		// Creates a map that contains the pairs <index, eigevalue>
		final AbstractIntDoubleMap map = new OpenIntDoubleHashMap(n);
		for (int i = 0; i < n; i++)
			map.put(i, Math.abs(lambda.get(i)));
		final IntArrayList list = new IntArrayList();
		// Sorts the map on the value
		map.keysSortedByValue(list);
		// Gets the index of the second smallest element
		final int i_2 = list.get(1);
		// y_2 = D^(-1/2) * z_2
		final DoubleMatrix1D y_2 = e.getV().viewColumn(i_2).copy();
		y_2.assign(d_minus_1_2, DoubleFunctions.mult);
		// Creates a map that contains the pairs <i, y_2[i]>
		map.clear();
		for (int i = 0; i < n; i++)
			map.put(i, y_2.get(i));
		// Sorts the map on the value
		map.keysSortedByValue(list);
		// Search the element in the map previuosly ordered that minimizes the
		// cut of the partition
		double best_cut = Double.POSITIVE_INFINITY;
		final int[][] partition = new int[2][];
		// The array v contains all the elements of the graph ordered by their
		// projection on vector y_2
		final int[] c = list.elements();
		// For each admissible splitting point i
		for (int i = 1; i < n; i++) {
			// The array a contains all the elements that have a projection on
			// vector y_2 less or equal to the one of i-th element
			// The array b contains the remaining elements
			final int[] a = new int[i];
			final int[] b = new int[n - i];
			System.arraycopy(c, 0, a, 0, i);
			System.arraycopy(c, i, b, 0, n - i);
			final double cut = Ncut(W, a, b, c);
			if (cut < best_cut) {
				best_cut = cut;
				partition[0] = a;
				partition[1] = b;
			}
		}
		return partition;
	}

	/**
	 * Splits recursively the points of the graph while the value of the best
	 * cut found is less of a specified limit (the alpha star factor).
	 * 
	 * @param W
	 *            the weight matrix of the graph
	 * @param alphaStar
	 *            the alpha star factor
	 * @return an array of sets of points (partitions)
	 */
	public int[][] partition(final DoubleMatrix2D W/* , double alpha_star */) {
		// If the graph contains only one point
		if (W.columns() == 1) {
			int[][] p = new int[1][1];
			p[0][0] = 0;
			return p;
		}
		// Otherwise
		// Computes the best cut
		final int[][] cut = bestCut(W);
		// Computes the value of the found cut
		final double cutVal = Ncut(W, cut[0], cut[1], null);
		// If the value is less than alpha star
		if (cutVal < alphaStar) {
			// Recursively partitions the first one found ...
			final DoubleMatrix2D W0 = W.viewSelection(cut[0], cut[0]);
			final int[][] p0 = partition(W0 /* , alpha_star */);
			// ... and the second one
			final DoubleMatrix2D W1 = W.viewSelection(cut[1], cut[1]);
			final int[][] p1 = partition(W1 /* , alpha_star */);
			// Merges the partitions found in the previous recursive steps
			final int[][] p = new int[p0.length + p1.length][];
			for (int i = 0; i < p0.length; i++) {
				p[i] = new int[p0[i].length];
				for (int j = 0; j < p0[i].length; j++)
					p[i][j] = cut[0][p0[i][j]];
			}
			for (int i = 0; i < p1.length; i++) {
				p[i + p0.length] = new int[p1[i].length];
				for (int j = 0; j < p1[i].length; j++)
					p[i + p0.length][j] = cut[1][p1[i][j]];
			}
			return p;
		}
		// Otherwise returns the partitions found in current step
		// w/o recursive invocation
		int[][] p = new int[1][W.columns()];
		for (int i = 0; i < p[0].length; i++)
			p[0][i] = i;
		return p;
	}

	/**
	 * Returns the number of clusters found.
	 * 
	 * @return the number of clusters
	 */
	public int numberOfClusters() {
		return numOfClusters;
	}


	/**
	 * Sets the new value of the alpha star factor.
	 * 
	 * @param alphaStar
	 *            the new value (0 &lt; alpha_star &lt; 1)
	 * @exception Exception
	 *                if alpha_star is not between 0 and 1
	 */
	public void setAlphaStar(final double alphaStar){
		if ((alphaStar > 0) && (alphaStar < 1))
			this.alphaStar = alphaStar;
		else
			throw new IllegalArgumentException("alpha_star must be between 0 and 1");
	}

	/**
	 * Returns the current value of the alpha star factor.
	 * 
	 * @return the alpha star factor
	 */
	public double getAlphaStar() {
		return alphaStar;
	}

	/**
	 * Returns the tip text for this property
	 * 
	 * @return tip text for this property suitable for displaying in the
	 *         explorer/experimenter gui
	 */
	public String alphaStarTipText() {
		return "set maximum allowable normalized cut value. The algorithm stops the recursive partitioning when it does not find a cut that has a value below this factor. Use this argument to limit the number of clusters.";
	}

	/**
	 * Sets the use of sparse representation for similarity matrix.
	 * 
	 * @param useSparseMatrix
	 *            true for sparse matrix representation
	 */
	public void setUseSparseMatrix(final boolean useSparseMatrix) {
		this.useSparseMatrix = useSparseMatrix;
	}

	/**
	 * Returns the status of using sparse matrix flag.
	 * 
	 * @return the status of using sparse matrix flag
	 */
	public boolean getUseSparseMatrix() {
		return useSparseMatrix;
	}

	/**
	 * Returns the tip text for this property.
	 * 
	 * @return tip text for this property suitable for displaying in the
	 *         explorer/experimenter gui
	 */
	public String useSparseMatrixTipText() {
		return "use sparse representation for similarity matrix. It can improve the memory efficiency";
	}

	/**
	 * Default constructor.
	 **/
	public SpectralClusterer() {
	}

}