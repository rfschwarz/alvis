/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle;

import com.dictiography.collections.IndexedTreeMap;
import com.general.containerModel.impl.MapDefaultValueDecorator;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class SequenceBundleColorModel{
	private static final long serialVersionUID=1l;
	
	public static final int SELECTION_COLOR=-1;
	public static final int BACKGROUND_COLOR=-2;
	public static final int SELECTION_CARET_COLOR=-3;
	public static final int SELECTION_MARKER_COLOR=-4;
	public static final int FONT_COLOR=-5;
	public static final int CONSENSUS_COLOR=-6;
	public static final Color DEFAULT_GROUP_COLOR=new Color(0,0,80);
	public static final Color DEFAULT_ALPHABET_COLOR=Color.BLUE;
	public static final Color DEFAULT_SELECTION_MARKER_COLOR=new Color(255, 204, 51, 172);
	public static final Color DEFAULT_SELECTION_CARET_COLOR=new Color(255, 102, 0, 255);
	public static final Color DEFAULT_FONT_COLOR=new Color(0,0,80);
	public static final Color DEFAULT_CONSENSUS_COLOR=Color.ORANGE;
	public static final Color[] DEFAULT_GROUP_COLORS = new Color[] {
		DEFAULT_GROUP_COLOR,
		new Color(55,126,184),
		new Color(255,127,0),		
		new Color(77,175,74),
		new Color(152,78,163),
		new Color(247,129,191),
		new Color(228,26,28)		
		};
	
	
	Color selectionColor;
	Color backgroundColor;
	Color selectionMarkerColor;
	Color selectionCaretColor;
	Color fontColor;
	Color consensusColor;
	Map<Integer, Color> groupColors;
	Map<Character, Color> alphabetColors;
	
	public SequenceBundleColorModel() {
		groupColors = new MapDefaultValueDecorator<>(new IndexedTreeMap<Integer, Color>(), DEFAULT_GROUP_COLOR);
		alphabetColors = new MapDefaultValueDecorator<>(new HashMap<Character, Color>(), DEFAULT_ALPHABET_COLOR);
		setDefaultColors();
	}
	
	public SequenceBundleColorModel(Map<Integer, Color> groupColors, 
			Color selectionColor, 
			Color backgroundColor,
			Color selectionMarkerColor,
			Color selectionCaretColor,
			Color fontColor,
			Color consensusColor) {
		this();
		this.groupColors.putAll(groupColors);
		this.selectionColor=selectionColor;
		this.backgroundColor=backgroundColor;
		this.selectionMarkerColor=selectionMarkerColor;
		this.selectionCaretColor=selectionCaretColor;
		this.fontColor = fontColor;
		this.consensusColor = consensusColor;
	}
	
	/**
	 * copy constructor
	 * @param otherModel 
	 */
	public SequenceBundleColorModel(SequenceBundleColorModel otherModel){
		this();
		this.groupColors.putAll(otherModel.getGroupColors());
		this.backgroundColor=otherModel.getBackgroundColor();
		this.consensusColor=otherModel.getConsensusColor();
		this.fontColor=otherModel.getFontColor();
		this.selectionCaretColor=otherModel.getSelectionCaretColor();
		this.selectionColor=otherModel.getSelectionColor();
		this.selectionMarkerColor=otherModel.getSelectionMarkerColor();
	}
	
	public void setDefaultColors() {
		this.groupColors = new MapDefaultValueDecorator<>(this.groupColors, DEFAULT_GROUP_COLOR);
		this.selectionColor=Color.RED;
		this.backgroundColor=Color.WHITE;
		this.selectionMarkerColor=DEFAULT_SELECTION_MARKER_COLOR;
		this.selectionCaretColor=DEFAULT_SELECTION_CARET_COLOR;
		this.fontColor = DEFAULT_FONT_COLOR;
		this.consensusColor = DEFAULT_CONSENSUS_COLOR;
		for (int i=0;i<DEFAULT_GROUP_COLORS.length;i++) {
			this.groupColors.put(i, DEFAULT_GROUP_COLORS[i]);
		}	
	}

	/**
	 * @return the selectionColor
	 */
	public Color getSelectionColor() {
		return selectionColor;
	}

	/**
	 * @param selectionColor the selectionColor to set
	 */
	public void setSelectionColor(Color selectionColor) {
		this.selectionColor = selectionColor;
	}

	public Color getConsensusColor() {
		return consensusColor;
	}
	
	public void setConsensusColor(Color consensusColor){
		this.consensusColor = consensusColor;
	}
	/**
	 * @return the backgroundColor
	 */
	public Color getBackgroundColor() {
		return backgroundColor;
	}

	/**
	 * @param backgroundColor the backgroundColor to set
	 */
	public void setBackgroundColor(Color backgroundColor) {
		this.backgroundColor = backgroundColor;
	}

	/**
	 * @return the selectionMarkerColor
	 */
	public Color getSelectionMarkerColor() {
		return selectionMarkerColor;
	}

	/**
	 * @param selectionMarkerColor the selectionMarkerColor to set
	 */
	public void setSelectionMarkerColor(Color selectionMarkerColor) {
		this.selectionMarkerColor = selectionMarkerColor;
	}

	/**
	 * @return the selectionCaretColor
	 */
	public Color getSelectionCaretColor() {
		return selectionCaretColor;
	}

	/**
	 * @param selectionCaretColor the selectionCaretColor to set
	 */
	public void setSelectionCaretColor(Color selectionCaretColor) {
		this.selectionCaretColor = selectionCaretColor;
	}

	/**
	 * @return the fontColor
	 */
	public Color getFontColor() {
		return fontColor;
	}

	/**
	 * @param fontColor the fontColor to set
	 */
	public void setFontColor(Color fontColor) {
		this.fontColor = fontColor;
	}
	
	@Override
	public int hashCode() {
		int hash = 5;
		hash = 97 * hash + Objects.hashCode(this.selectionColor);
		hash = 97 * hash + Objects.hashCode(this.backgroundColor);
		hash = 97 * hash + Objects.hashCode(this.selectionMarkerColor);
		hash = 97 * hash + Objects.hashCode(this.selectionCaretColor);
		hash = 97 * hash + Objects.hashCode(this.fontColor);
		hash = 97 * hash + Objects.hashCode(this.consensusColor);
		hash = 97 * hash + Objects.hashCode(this.groupColors);
		return hash;
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == null) {
			return false;
		}
		if (getClass() != obj.getClass()) {
			return false;
		}
		final SequenceBundleColorModel other = (SequenceBundleColorModel) obj;
		if (!Objects.equals(this.selectionColor, other.selectionColor)) {
			return false;
		}
		if (!Objects.equals(this.backgroundColor, other.backgroundColor)) {
			return false;
		}
		if (!Objects.equals(this.selectionMarkerColor, other.selectionMarkerColor)) {
			return false;
		}
		if (!Objects.equals(this.selectionCaretColor, other.selectionCaretColor)) {
			return false;
		}
		if (!Objects.equals(this.fontColor, other.fontColor)) {
			return false;
		}
		if (!Objects.equals(this.consensusColor, other.consensusColor)) {
			return false;
		}
		if (!Objects.equals(this.groupColors, other.groupColors)) {
			return false;
		}
		return true;
	}

	public Map<Integer, Color> getGroupColors() {
		return groupColors;
	}

	public Map<Character, Color> getAlphabetColors() {
		return alphabetColors;
	}


	
	
	
}
