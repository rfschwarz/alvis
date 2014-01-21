/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import com.general.utils.StringUtils;
import de.biozentrum.bioinformatik.sequence.SequenceAlphabet;
import gui.ReorderedImmutableSequenceAlphabet;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.biojava.bio.Annotation;
import org.biojava.bio.BioException;
import org.biojava.bio.seq.ProteinTools;
import org.biojava.bio.symbol.AtomicSymbol;
import org.biojava.bio.symbol.Symbol;
import processing.core.PGraphics;
import org.biojava3.aaproperties.PeptideProperties;
import processing.core.PApplet;

/**
 *
 * @author rfs
 */
public class DefaultAminoAcidLegendRenderer extends AbstractLegendRenderer{
	public static final int CATEGORY_TEXT_SIZE=18;
	
	public static final Color COLOR_CHARGED = new Color(166,206,227);
	public static final Color COLOR_POLAR = new Color(31,120,180);
	public static final Color COLOR_HYDROPHOBIC = new Color(178,223,138);
	public static final Color COLOR_ELSE = Color.GRAY;
	private static enum Category {CHARGED, POLAR, HYDROPHOBIC};
	public static final Map<Category, Color> colorMap = new HashMap<>();
	static{
		colorMap.put(Category.CHARGED, COLOR_CHARGED);
		colorMap.put(Category.HYDROPHOBIC, COLOR_HYDROPHOBIC);
		colorMap.put(Category.POLAR, COLOR_POLAR);
	}
	
	public static final Map<Category, String> legendMap = new HashMap<>();
	static{
		legendMap.put(Category.CHARGED, "charged");
		legendMap.put(Category.HYDROPHOBIC, "hydrophobic");
		legendMap.put(Category.POLAR, "polar");
	}
	
	public static final Map<Character, Category> aaMap = new LinkedHashMap<>();
	static{
		aaMap.put('R', Category.CHARGED);
		aaMap.put('K', Category.CHARGED);
		aaMap.put('D', Category.CHARGED);
		aaMap.put('E', Category.CHARGED);
		
		aaMap.put('Q', Category.POLAR);
		aaMap.put('N', Category.POLAR);
		aaMap.put('H', Category.POLAR);
		aaMap.put('S', Category.POLAR);
		aaMap.put('T', Category.POLAR);
		aaMap.put('Y', Category.POLAR);
		aaMap.put('C', Category.POLAR);
		aaMap.put('M', Category.POLAR);
		aaMap.put('W', Category.POLAR);
		
		aaMap.put('A', Category.HYDROPHOBIC);
		aaMap.put('I', Category.HYDROPHOBIC);
		aaMap.put('L', Category.HYDROPHOBIC);
		aaMap.put('F', Category.HYDROPHOBIC);
		aaMap.put('V', Category.HYDROPHOBIC);
		aaMap.put('P', Category.HYDROPHOBIC);
		aaMap.put('G', Category.HYDROPHOBIC);
	}
	
	private boolean doReorder=false;
	
	public DefaultAminoAcidLegendRenderer(SequenceAlphabet alphabet) {
		this(alphabet, true);
	}
	
	public DefaultAminoAcidLegendRenderer(SequenceAlphabet alphabet, boolean doReorder){
		this.doReorder = doReorder;
		if (this.doReorder) {
			this.alphabet = new ReorderedImmutableSequenceAlphabet(requestedAlphabetOrder(alphabet), alphabet);
		} else {
			this.alphabet = alphabet;
		}
	}

	@Override
	public BufferedImage renderLegend(PGraphics g, int cellHeight, int offsetY) {
		
        g.beginDraw();

		g.background (0,0,0,0);
        g.smooth();

		// begin draw legend and horizontal lines
        g.textSize(DEFAULT_TEXT_SIZE_ALPHABET);
        g.stroke(0,0,80,25);
		int fontSize = cellHeight - 2;
		//g.textSize(fontSize);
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
				
				Color chemPropColor=chemPropColor = colorMap.get(aaMap.get(letter));
				if (chemPropColor==null) {
					chemPropColor=COLOR_ELSE;
				}
				
				g.fill(0,0,80,255);
				g.textAlign(g.LEFT);
				g.text(letter, DEFAULT_OFFSET_X, pos);
				g.text(threeLetter, DEFAULT_OFFSET_X + 30, pos);
				g.fill(chemPropColor.getRGB(), 255);
				g.rect(DEFAULT_OFFSET_X + 80, offsetY + i*cellHeight, cellHeight, cellHeight);
            } else {
				g.fill(0,0,80,255);
                g.text(DEFAULT_GAP_CHAR, DEFAULT_OFFSET_X, pos);
            }
        }
		

		// draw legend for charged
		g.pushMatrix();
		g.fill(COLOR_CHARGED.getRGB(), 255);
		g.textAlign(g.CENTER);
		g.textSize(CATEGORY_TEXT_SIZE);
		g.translate(DEFAULT_OFFSET_X + 125, offsetY + alphabet.indexOf('D') * cellHeight);
		g.rotate((float) Math.toRadians(-90));		
		g.text(legendMap.get(Category.CHARGED), 0,0);
		g.popMatrix();

		// draw legend for polar
		g.pushMatrix();
		g.fill(COLOR_POLAR.getRGB(), 255);
		g.textAlign(g.CENTER);
		g.textSize(CATEGORY_TEXT_SIZE);
		g.translate(DEFAULT_OFFSET_X + 125, offsetY + alphabet.indexOf('T') * cellHeight + 10);
		g.rotate((float) Math.toRadians(-90));		
		g.text(legendMap.get(Category.POLAR), 0,0);
		g.popMatrix();

		// draw legend for hydrophobic
		g.pushMatrix();
		g.fill(COLOR_HYDROPHOBIC.getRGB(), 255);
		g.textAlign(g.CENTER);
		g.textSize(CATEGORY_TEXT_SIZE);
		g.translate(DEFAULT_OFFSET_X + 125, offsetY + alphabet.indexOf('F') * cellHeight + 10);
		g.rotate((float) Math.toRadians(-90));		
		g.text(legendMap.get(Category.HYDROPHOBIC), 0,0);
		g.popMatrix();

        // end draw legend
		g.endDraw();
		return (BufferedImage) g.get().getNative();        		
	}	
	
	public static int[] requestedAlphabetOrder(SequenceAlphabet alphabet) {
		int[] retval = new int[alphabet.size()];
		ArrayList<Character> newOrder = new ArrayList<>(aaMap.keySet());		
		assert(alphabet.size()>=newOrder.size());		
		int overflow = newOrder.size();
		for (int i=0;i<alphabet.size();i++) {
			int index = newOrder.indexOf(alphabet.characterAt(i));
			if (index<0) {
				index = overflow++;
			}
			retval[i] = index;
		}
		return retval;
	}
}
