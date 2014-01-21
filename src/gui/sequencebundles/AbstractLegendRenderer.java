/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import gui.sequencebundles.DefaultLegendRenderer;
import gui.sequencebundles.DefaultAminoAcidLegendRenderer;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.awt.Image;
import java.awt.image.BufferedImage;
import processing.core.PGraphics;

/**
 *
 * @author rfs
 */
public abstract class AbstractLegendRenderer {
	public final static int DEFAULT_TEXT_SIZE_ALPHABET=15;
	public final static int DEFAULT_OFFSET_X = 13;
	public final static char DEFAULT_GAP_CHAR='-';
	
	protected SequenceAlphabet alphabet=null;
	
	public AbstractLegendRenderer(){}
	
	public AbstractLegendRenderer(SequenceAlphabet alphabet) {
		this.alphabet = alphabet;
	}

	public abstract BufferedImage renderLegend(PGraphics g, int cellHeight, int offsetY);
	
	public static AbstractLegendRenderer createDefaultLegendRenderer(SequenceAlphabet alpha) {
		if (alpha.equals(SequenceAlphabet.AMINOACIDS)) {
			return new DefaultAminoAcidLegendRenderer(alpha);
			//return new DefaultLegendRenderer(alpha);
		} else {
			return new DefaultLegendRenderer(alpha);
		}
	}
	
	/**
	 * @return the alphabet
	 */
	public SequenceAlphabet getAlphabet() {
		return alphabet;
	}
}
