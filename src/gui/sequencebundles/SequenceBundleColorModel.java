/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundles;

import com.general.containerModel.impl.MapDefaultValueDecorator;
import de.biozentrum.bioinformatik.color.ColorChangedEvent;
import de.biozentrum.bioinformatik.color.ColorModel;
import java.awt.Color;
import java.util.Map;

/**
 *
 * @author rfs
 */
public class SequenceBundleColorModel extends ColorModel<Integer>{
	Color selectionColor;
	Color backgroundColor;
	public static final int SELECTION_COLOR=-1;
	public static final int BACKGROUND_COLOR=-2;
	public static final Color DEFAULT_GROUP_COLOR=new Color(0,0,80);
	
	public SequenceBundleColorModel() {
		this.colorMap = new MapDefaultValueDecorator<>(this.colorMap, DEFAULT_GROUP_COLOR);
		this.selectionColor=Color.RED;
		this.backgroundColor=Color.WHITE;
	}
	
	public SequenceBundleColorModel(Map<Integer, Color> groupColors, Color selectionColor, Color backgroundColor) {
		this.colorMap = new MapDefaultValueDecorator<>(groupColors, DEFAULT_GROUP_COLOR);
		this.selectionColor=selectionColor;
		this.backgroundColor=backgroundColor;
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
		Color oldCol = this.selectionColor;
		this.selectionColor = selectionColor;
		if (!oldCol.equals(this.selectionColor)) {
			fireColorModelChanged(SELECTION_COLOR, oldCol, this.selectionColor, ColorChangedEvent.UPDATE);
		}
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
		Color oldCol = this.backgroundColor;
		this.backgroundColor = backgroundColor;
		if (!oldCol.equals(this.backgroundColor)) {
			fireColorModelChanged(BACKGROUND_COLOR, oldCol, this.backgroundColor, ColorChangedEvent.UPDATE);
		}
	}
	
}
