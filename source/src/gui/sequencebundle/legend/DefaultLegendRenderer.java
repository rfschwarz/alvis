/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle.legend;

import com.general.utils.GUIutils;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.sequencebundle.SequenceBundleColorModel;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;


public class DefaultLegendRenderer extends AbstractLegendRenderer {	
	
	public DefaultLegendRenderer(SequenceAlphabet alphabet) {
		this(alphabet, new SequenceBundleColorModel());
	}
	
	public DefaultLegendRenderer(SequenceAlphabet alphabet, SequenceBundleColorModel colorModel) {
		super(alphabet, colorModel);
	}

	DefaultLegendRenderer() {
		throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
	}

	@Override
	public BufferedImage renderLegend(int cellHeight, int offsetY) {
		BufferedImage img = new BufferedImage(DEFAULT_OFFSET_X + 50, offsetY + (alphabet.size()+1)*cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		
		// begin draw legend and horizontal lines
		Font f = new Font(g.getFont().getName(), g.getFont().getStyle(), DEFAULT_TEXT_SIZE_ALPHABET);
		g.setFont(f);
		g.setColor(colorModel.getFontColor());

		int fontSize = cellHeight - 2;

        for (int i=0; i<=getAlphabet().size(); i++) {
			int pos = offsetY + (i+1) * cellHeight - (cellHeight-(fontSize-5))/2; 
            if (i<getAlphabet().size()) {
                g.drawString(getAlphabet().characterAt(i).toString().toUpperCase(), DEFAULT_OFFSET_X, pos);
            } else {
                g.drawString(Character.toString(DEFAULT_GAP_CHAR), DEFAULT_OFFSET_X, pos);
            }
        }
        // end draw legend
		g.dispose();
		return img;        		
		
	}
	
}
