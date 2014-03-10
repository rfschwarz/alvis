/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle.legend;

import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.sequencebundle.SequenceBundleColorModel;
import gui.sequencebundle.aaindex.AAIndexEntry;
import java.awt.image.BufferedImage;
import javax.management.ImmutableDescriptor;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public abstract class AbstractLegendRenderer {
	public final static int DEFAULT_TEXT_SIZE_ALPHABET=15;
	public final static int DEFAULT_OFFSET_X = 13;
	public final static char DEFAULT_GAP_CHAR='-';
	
	SequenceAlphabet alphabet;
	SequenceBundleColorModel colorModel;
	
	public AbstractLegendRenderer(){
		this.alphabet=null;
		this.colorModel = new SequenceBundleColorModel();
	}
	
	public AbstractLegendRenderer(SequenceAlphabet alphabet, SequenceBundleColorModel colorModel) {
		this.alphabet = alphabet;
		this.colorModel = colorModel;
	}

	public abstract BufferedImage renderLegend(int cellHeight, int offsetY);
	
	public static AbstractLegendRenderer createDefaultLegendRenderer(SequenceAlphabet alpha, SequenceBundleColorModel colorModel) {
		if (alpha.equals(SequenceAlphabet.AMINOACIDS)) {
			return new DefaultAminoAcidLegendRenderer(alpha, colorModel);
			//return new DefaultLegendRenderer(alpha);
		} else {
			return new DefaultLegendRenderer(alpha, colorModel);
		}
	}
	
	public static AbstractLegendRenderer createAAIndexLegendRenderer(SequenceAlphabet alpha, SequenceBundleColorModel colorModel, AAIndexEntry aaindex){
		return new AAIndexAminoAcidLegendRenderer(alpha, aaindex, colorModel);
	}
	
	/**
	 * @return the alphabet
	 */
	public SequenceAlphabet getAlphabet() {
		return alphabet;
	}

	/**
	 * @return the colorModel
	 */
	public SequenceBundleColorModel getColorModel() {
		return colorModel;
	}

	/**
	 * @param colorModel the colorModel to set
	 */
	public void setColorModel(SequenceBundleColorModel colorModel) {
		this.colorModel = colorModel;
	}

	/**
	 * @param alphabet the alphabet to set
	 */
	public void setAlphabet(SequenceAlphabet alphabet) {
		this.alphabet = alphabet;
	}
}
