/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle.legend;

import com.general.utils.GUIutils;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.sequencebundle.SequenceBundleColorModel;
import gui.sequencebundle.SequenceBundleConfig;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;


public class DefaultLegendRenderer extends AbstractLegendRenderer {	
	private Dimension legendSize;
	
	public DefaultLegendRenderer(SequenceAlphabet alphabet) {
		this(alphabet, new SequenceBundleConfig());
		initSize();
	}
	
	public DefaultLegendRenderer(SequenceAlphabet alphabet, SequenceBundleConfig bundleConfig) {
		super(alphabet, bundleConfig);
		initSize();
	}

	@Override
	public BufferedImage renderLegend() {
		int cellHeight = bundleConfig.getCellHeight();
		int offsetY = bundleConfig.getOffsetY();
		BufferedImage img = createBufferedImage(legendSize.width, legendSize.height);
		Graphics2D g = createBufferedImageGraphics(img);
		
		// begin draw legend and horizontal lines
		Font f = new Font(g.getFont().getName(), g.getFont().getStyle(), DEFAULT_TEXT_SIZE_ALPHABET);
		g.setFont(f);
		g.setColor(bundleConfig.getColorModel().getFontColor());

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

	protected void initSize() {
		legendSize = new Dimension(DEFAULT_OFFSET_X + 50, bundleConfig.getOffsetY() + (alphabet.size()+1) * bundleConfig.getCellHeight());
	}

	@Override
	public Dimension getLegendSize() {
		return legendSize;
	}
	
}
