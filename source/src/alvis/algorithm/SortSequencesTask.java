/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package alvis.algorithm;

import alvis.AlvisDataModel;
import alvis.algorithm.matrix.FisherScoresMatrix;
import com.general.containerModel.Nameable;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.events.AlignmentStructureChangedEvent;
import de.biozentrum.bioinformatik.alignment.events.MAEvent;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.util.Collections;
import java.util.Comparator;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import org.jblas.DoubleMatrix;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class SortSequencesTask extends SwingWorker<Object,Integer>{
	private final AlvisDataModel dataModel;
	private final Comparator<Sequence> comparator;
	public SortSequencesTask(AlvisDataModel dataModel, Comparator<Sequence> comparator){
		this.dataModel = dataModel;
		this.comparator = comparator;
	}
	
	public void doit() {
		try {
			doInBackground();
		} catch (Exception ex){
			ex.printStackTrace();
		}
	}
	@Override
	protected Object doInBackground() throws Exception {
		// modify alignment in place
		final MultipleAlignment alignment = dataModel.getAlignment();
		int[] order = GeneralUtils.order(alignment.getSequences(), comparator);
		Collections.sort(alignment.getSequences(), comparator);
		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				alignment.fireAlignmentModelEvent(new AlignmentStructureChangedEvent(this, 0, alignment.rows(), AlignmentStructureChangedEvent.ModifiedStructure.ROWS, MAEvent.MAEventType.UPDATE));
			}
		});
		FisherScoresMatrix oldFisher = dataModel.getFisherScores();
		FisherScoresMatrix newFisher = new FisherScoresMatrix(oldFisher.getRows(order), oldFisher.getColumnHeader(), oldFisher.getAlphabet());
		for (Nameable id:dataModel.getKernelMatrices().keySet()){
			DoubleMatrix oldK = dataModel.getKernelMatrix(id);
			DoubleMatrix newK = oldK.get(order, order);
			dataModel.addKernelMatrix(id, newK);
		}
		DoubleMatrix[] newSVD = new DoubleMatrix[3];
		newSVD[0]=dataModel.getFisherKernelSVD()[0].getRows(order);
		newSVD[1]=dataModel.getFisherKernelSVD()[1];
		newSVD[2]=dataModel.getFisherKernelSVD()[2];
		dataModel.setFisherScores(newFisher);
		dataModel.setFisherKernelSVD(newSVD);
		return null;
	}
	
}
