/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle.legend;

import com.dictiography.collections.IndexedNavigableMap;
import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.utils.GUIutils;
import com.general.utils.GeneralUtils;
import com.general.utils.StringUtils;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.sequencebundle.SequenceBundleColorModel;
import gui.sequencebundle.aaindex.AAIndexEntry;
import static gui.sequencebundle.legend.AbstractLegendRenderer.DEFAULT_GAP_CHAR;
import static gui.sequencebundle.legend.AbstractLegendRenderer.DEFAULT_OFFSET_X;
import static gui.sequencebundle.legend.AbstractLegendRenderer.DEFAULT_TEXT_SIZE_ALPHABET;
import static gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.CATEGORY_TEXT_SIZE;
import static gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.COLOR_CHARGED;
import static gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.COLOR_HYDROPHOBIC;
import static gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.COLOR_POLAR;
import gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.Category;
import static gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.aaMap;
import static gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.colorMap;
import static gui.sequencebundle.legend.DefaultAminoAcidLegendRenderer.legendMap;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.biojava.bio.BioException;
import org.biojava.bio.seq.ProteinTools;
import org.biojava.bio.symbol.AtomicSymbol;
import org.biojava.bio.symbol.Symbol;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class AAIndexAminoAcidLegendRenderer extends AbstractLegendRenderer{
	private final AAIndexEntry aaindex;
	private Map<Character, Color> aaIndexColorMap;

	public AAIndexAminoAcidLegendRenderer(SequenceAlphabet alphabet, AAIndexEntry aaindex) {
		this.aaindex = aaindex;
		this.alphabet = new ReorderedImmutableSequenceAlphabet(requestedAlphabetOrder(alphabet), alphabet);
		this.colorModel=new SequenceBundleColorModel();
		initGradient();
	}

	public AAIndexAminoAcidLegendRenderer(SequenceAlphabet alphabet, AAIndexEntry aaindex, SequenceBundleColorModel colorModel) {
		this.aaindex = aaindex;
		this.alphabet = new ReorderedImmutableSequenceAlphabet(requestedAlphabetOrder(alphabet), alphabet);
		this.colorModel=colorModel;
		initGradient();
	}

	private void initGradient() {
		double[] values = GeneralUtils.doubleArrayToDouble(aaindex.getAminoAcidIndices().values().toArray(new Double[]{}));
		Color[] colors = GUIutils.createColorGradient(Color.WHITE, Color.MAGENTA, values, 20);
		Character[] keys = aaindex.getAminoAcidIndices().navigableKeySet().toArray(new Character[]{});
		aaIndexColorMap = new HashMap<>(keys.length);
		for (int i=0;i<keys.length;i++){
			aaIndexColorMap.put(keys[i], colors[i]);
		}
	}
	
	@Override
	public BufferedImage renderLegend(int cellHeight, int offsetY) {
		BufferedImage img = new BufferedImage(DEFAULT_OFFSET_X + 150, offsetY + (alphabet.size()+1)*cellHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);

		int fontSize = cellHeight - 2;
		AffineTransform trans = g.getTransform();		
		g.setColor(colorModel.getFontColor());				
		String text = aaindex.getDataDescription();
		g.translate(DEFAULT_OFFSET_X + 145, getTextPositionForCentering(g, text, alphabet.characterAt(0), alphabet.characterAt(alphabet.size()-1), offsetY, cellHeight));
		g.rotate((float) Math.toRadians(-90));		
		g.drawString(text, 0, 0);
		g.setTransform(trans);
		
        for (int i=0; i<=getAlphabet().size(); i++) {
			int pos = offsetY + (i+1) * cellHeight - (cellHeight-(fontSize-5))/2; 
            if (i<getAlphabet().size()) {
				Character letter = getAlphabet().characterAt(i);
				String threeLetter;
				try {
					Symbol symbol = ProteinTools.getAlphabet().getTokenization("token").parseToken(letter.toString());
					if (symbol instanceof AtomicSymbol) { // not ambiguous
						threeLetter = symbol.getName();
					} else {
						threeLetter = "*";
					}
					threeLetter = StringUtils.firstCharToCapital(threeLetter);
				} catch (BioException ex) {
					threeLetter="<unk>";
				}
				
				Color chemPropColor= aaIndexColorMap.get(letter);
				if (chemPropColor==null) {
					chemPropColor=DefaultAminoAcidLegendRenderer.COLOR_ELSE;
				}

				Font f = new Font(g.getFont().getName(), g.getFont().getStyle(), DEFAULT_TEXT_SIZE_ALPHABET);
				g.setFont(f);
				g.setColor(colorModel.getFontColor());				
				g.drawString(Character.toString(letter), DEFAULT_OFFSET_X, pos);
				g.drawString(threeLetter, DEFAULT_OFFSET_X + 30, pos);

				Double value = aaindex.getAminoAcidIndices().get(letter);
				if (value!=null) {
					f = new Font(g.getFont().getName(), g.getFont().getStyle(), DEFAULT_TEXT_SIZE_ALPHABET-4);
					g.setFont(f);
					
					g.drawString(new DecimalFormat("##.##").format(value), DEFAULT_OFFSET_X + 80 + cellHeight, offsetY + (i+1)*cellHeight - 5);
				}
				g.setColor(chemPropColor);
				g.fillRect(DEFAULT_OFFSET_X + 70, offsetY + i*cellHeight, cellHeight, cellHeight);
				
            } else {
				g.setColor(colorModel.getFontColor());
                g.drawString(Character.toString(DEFAULT_GAP_CHAR), DEFAULT_OFFSET_X, pos);
				g.drawString("Gap", DEFAULT_OFFSET_X + 30, pos);				
            }
        }
		
//		AffineTransform trans = g.getTransform();
//		f = new Font(g.getFont().getName(), g.getFont().getStyle(), CATEGORY_TEXT_SIZE);
//		g.setFont(f);
//		
//		// draw legend for charged
//		g.setColor(COLOR_CHARGED);
//		String text = legendMap.get(Category.CHARGED);
//		g.translate(DEFAULT_OFFSET_X + 125, 20);
//		g.rotate((float) Math.toRadians(-90));		
//		g.drawString(text, 0,0);
//		g.setTransform(trans);
//
//		// draw legend for polar
//		g.setColor(COLOR_POLAR);
//		text = legendMap.get(Category.POLAR);
//		g.translate(DEFAULT_OFFSET_X + 125, 40);
//		g.rotate((float) Math.toRadians(-90));		
//		g.drawString(text, 0,0);
//		g.setTransform(trans);
//
//		// draw legend for hydrophobic
//		g.setColor(COLOR_HYDROPHOBIC);
//		text = legendMap.get(Category.HYDROPHOBIC);
//		g.translate(DEFAULT_OFFSET_X + 125, 60);
//		g.rotate((float) Math.toRadians(-90));		
//		g.drawString(text, 0,0);
//		g.setTransform(trans);

        // end draw legend
		g.dispose();
		return img;       
	}
	
	protected int[] requestedAlphabetOrder(SequenceAlphabet alphabet) {
		IndexedNavigableMap<Character, Double> map = aaindex.getAminoAcidIndices();
//		int[] orderIndex = GeneralUtils.order(map, new Comparator<Double>(){
//			@Override
//			public int compare(Double o1, Double o2) {
//				return Double.compare(o1, o2);
//			}
//		}, true);
		
		int[] orderIndex = GeneralUtils.order(new ArrayList<>(alphabet), new Comparator<Character>() {
			@Override
			public int compare(Character o1, Character o2) {
				Double d1 = aaindex.getAminoAcidIndices().get(o1);
				Double d2 = aaindex.getAminoAcidIndices().get(o2);
				if (d1==null) {
					d1 = 0.0;
				} 
				if (d2==null) {
					d2 = 0.0;
				}
				return -d1.compareTo(d2);
			}
		});
		int[] order = new int[alphabet.size()];
		for (int i=0;i<orderIndex.length;i++) {
			order[i]=orderIndex[i];
		}
		for (int i=orderIndex.length;i<alphabet.size();i++) {
			order[i]=i;
		}
		return order;
	}
	
	protected int getTextPositionForCentering(Graphics2D g, String text, char charFrom, char charTo, int offsetY, int cellHeight) {
			TextLayout tl = new TextLayout(text, g.getFont(), g.getFontRenderContext());
			int from = offsetY + alphabet.indexOf(charFrom) * cellHeight;
			int to = offsetY + alphabet.indexOf(charTo) * cellHeight;
			int textpos = (to+from)/2 + (int)tl.getBounds().getWidth()/2;
			return textpos;
	}
	
}
