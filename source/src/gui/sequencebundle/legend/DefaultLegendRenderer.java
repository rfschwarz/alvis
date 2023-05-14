/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package gui.sequencebundle.legend;

import de.biozentrum.bioinformatik.sequence.ReorderedImmutableSequenceAlphabet;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import de.biozentrum.bioinformatik.sequence.Symbol;
import gui.sequencebundle.SequenceBundleConfig;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.stream.IntStream;

public final class DefaultLegendRenderer extends AbstractLegendRenderer {

    private Dimension legendSize;

    public DefaultLegendRenderer(SequenceAlphabet alphabet) {
        this(alphabet, new SequenceBundleConfig());
        initSize();
    }

    public DefaultLegendRenderer(SequenceAlphabet alphabet, SequenceBundleConfig bundleConfig) {
        this.alphabet = new ReorderedImmutableSequenceAlphabet(requestedAlphabetOrder(alphabet), alphabet);
        this.bundleConfig = bundleConfig;

        initSize();
    }

    @Override
    public void renderLegend(Graphics2D g) {
        if (getAlphabet().isEmpty()) {
            return;
        }
        
        initSize();
        g = (Graphics2D) g.create();
        g.setTransform(new AffineTransform());
        setGlobalGraphicsParameters(g);

        int cellHeight = bundleConfig.getCellHeight();
        int offsetY = bundleConfig.getOffsetY();
        // begin draw legend and horizontal lines
        Font f = new Font(g.getFont().getName(), g.getFont().getStyle(), DEFAULT_TEXT_SIZE_ALPHABET);
        g.setFont(f);
        g.setColor(bundleConfig.getColorModel().getFontColor());

        int fontSize = cellHeight - 2;

        for (int i = 0; i <= getAlphabet().size(); i++) {
            int pos = offsetY + (i + 1) * cellHeight - (cellHeight - (fontSize - 5)) / 2;
            Symbol s;
            String name;
            if (i < getAlphabet().size()) {
                s = getAlphabet().characterAt(i);
                g.drawString(s.toString().toUpperCase(), DEFAULT_OFFSET_X, pos);
                name = s.getName();
            } else {
                g.drawString(this.alphabet.getGapSymbol().toString(), DEFAULT_OFFSET_X, pos);
                name = this.alphabet.getGapSymbol().getName();
            }
            if (name!=null) {
                g.drawString(name, DEFAULT_OFFSET_X + 30, pos);
            }
            
        }
        // end draw legend
        g.dispose();
    }

    @Override
    public BufferedImage renderLegend() {
        initSize();
        BufferedImage img = createBufferedImage(legendSize.width, legendSize.height);
        Graphics2D g = createBufferedImageGraphics(img);
        renderLegend(g);
        g.dispose();
        return img;

    }

    @Override
    protected void initSize() {
        legendSize = new Dimension(DEFAULT_OFFSET_X + 150, 2 * bundleConfig.getOffsetY() + (alphabet.size() + 1) * bundleConfig.getCellHeight());
    }

    @Override
    public Dimension getLegendSize() {
        return legendSize;
    }

    protected int[] requestedAlphabetOrder(SequenceAlphabet alphabet) {
        int[] retval = IntStream.range(0, alphabet.size()).toArray(); // same order as in alphabet
        return retval;
    }

}
