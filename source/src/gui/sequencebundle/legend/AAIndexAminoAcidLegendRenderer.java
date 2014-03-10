/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle.legend;

import com.dictiography.collections.IndexedNavigableMap;
import com.general.utils.GeneralUtils;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.sequencebundle.SequenceBundleColorModel;
import gui.sequencebundle.aaindex.AAIndexEntry;
import java.awt.image.BufferedImage;
import java.util.Comparator;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class AAIndexAminoAcidLegendRenderer extends DefaultAminoAcidLegendRenderer{
	private final AAIndexEntry aaindex;

	public AAIndexAminoAcidLegendRenderer(SequenceAlphabet alphabet, AAIndexEntry aaindex) {
		super(alphabet);
		this.aaindex = aaindex;
	}

	public AAIndexAminoAcidLegendRenderer(SequenceAlphabet alphabet, AAIndexEntry aaindex, SequenceBundleColorModel colorModel) {
		super(alphabet, colorModel);
		this.aaindex = aaindex;
	}

	@Override
	public BufferedImage renderLegend(int cellHeight, int offsetY) {
		return super.renderLegend(cellHeight, offsetY); //To change body of generated methods, choose Tools | Templates.
	}
	
	@Override
	public int[] requestedAlphabetOrder(SequenceAlphabet alphabet) {
		IndexedNavigableMap<String, Double> map = aaindex.getAminoAcidIndices();
		int[] order = GeneralUtils.order(map, new Comparator<Double>(){
			@Override
			public int compare(Double o1, Double o2) {
				return Double.compare(o1, o2);
			}
		}, true);
		return order;
	}
}
