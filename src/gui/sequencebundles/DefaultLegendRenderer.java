/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import java.awt.Image;
import java.awt.image.BufferedImage;
import processing.core.PGraphics;


public class DefaultLegendRenderer extends AbstractLegendRenderer {	
	public DefaultLegendRenderer(SequenceAlphabet alphabet) {
		super(alphabet);
	}

	@Override
	public BufferedImage renderLegend(PGraphics g, int cellHeight, int offsetY) {
        g.beginDraw();

		g.background (0,0,0,0);
        g.smooth();

		// begin draw legend and horizontal lines
        g.textSize(DEFAULT_TEXT_SIZE_ALPHABET);
        g.stroke(0,0,80,25);
		g.fill(0,0,80,255);
		int fontSize = cellHeight - 2;
		//g.textSize(fontSize);
        for (int i=0; i<=getAlphabet().size(); i++) {
			int pos = offsetY + (i+1) * cellHeight - (cellHeight-(fontSize-5))/2; 
            if (i<getAlphabet().size()) {
                g.text(getAlphabet().characterAt(i).toString().toUpperCase(), DEFAULT_OFFSET_X, pos);
            } else {
                g.text(DEFAULT_GAP_CHAR, DEFAULT_OFFSET_X, pos);
            }
        }
        // end draw legend
		g.endDraw();
		return (BufferedImage) g.get().getNative();        		
		
	}
	
}
