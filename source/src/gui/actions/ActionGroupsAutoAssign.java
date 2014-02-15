/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import alvis.Alvis;
import alvis.algorithms.KernelTools;
import alvis.algorithms.SpectralClusterer;
import cern.colt.matrix.tdouble.DoubleMatrix2D;
import com.general.containerModel.impl.MapListenerDecorator;
import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.Sequence;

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
		if (K==null) return;
		
		SpectralClusterer clusterer = new SpectralClusterer();
		clusterer.setAlphaStar(0.7);
		
		int[][] result=clusterer.partition(K);
		MapListenerDecorator<Sequence, Integer> groups = MapListenerDecorator.getInstance(Alvis.getInstance().getDataModel().getSequenceGroups());
		MultipleAlignment alignment = Alvis.getInstance().getDataModel().getAlignment();
		groups.setValueIsAdjusting(true);
		for (int group=1;group<=result.length;group++) {
			for (int index:result[group-1]) {
				Sequence seq = alignment.getSequence(index);
				groups.put(seq, group);
			}
		}
		groups.setValueIsAdjusting(false);
	}
}
