/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import com.general.containerModel.impl.MapDefaultValueDecorator;
import com.general.utils.GUIutils;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.ListCellRenderer;

/**
 *
 * @author rfs
 */
class SequenceListCellRenderer extends JLabel implements ListCellRenderer<Sequence> {
	private final Map<Sequence,Integer> sequenceGroups;
	private final Map<Integer, Color>  groupColors;
	
	public SequenceListCellRenderer(Map<Sequence,Integer> groups, Map<Integer, Color>  groupColors){
		setOpaque(true);
		this.sequenceGroups=groups;
		if (groupColors==null) {
			this.groupColors=new MapDefaultValueDecorator<>(new HashMap<Integer, Color>(), Color.WHITE);
		} else {
			this.groupColors = groupColors;
		}
	}
	public SequenceListCellRenderer() {
		this(null, null);
	}
	

	@Override
	public Component getListCellRendererComponent(JList<? extends Sequence> list, Sequence value, int index, boolean isSelected, boolean cellHasFocus) {
		//Font font = getFont();
		setText(value.getName());
		Color background;
		Color foreground;
		// check if this cell represents the current DnD drop location
		JList.DropLocation dropLocation = list.getDropLocation();
		if (dropLocation != null && !dropLocation.isInsert() && dropLocation.getIndex() == index) {
			background = Color.BLUE;
			foreground = Color.WHITE;
			// check if this cell is selected
		} else if (isSelected) {
			background = GUIConstants.BACKGROUND_COLOR;
			foreground = GUIConstants.FOREGROUND_COLOR;
			// unselected, and not the DnD drop location
		} else {
			background = Color.WHITE;
			foreground = GUIConstants.FOREGROUND_COLOR;
		}
		;
		setBackground(background);
		setForeground(foreground);
		
		if (this.sequenceGroups==null) return this;
		
		Integer group = this.sequenceGroups.get(value); 
		int squareWidth = 20;
		int squareHeight = Math.max(20, list.getFixedCellHeight());
		BufferedImage img = new BufferedImage(squareWidth,squareHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		GUIutils.setQualityRenderingHints(g);
		g.setColor(groupColors.get(group));
		g.fillRect(0, 0, squareWidth, squareHeight);		
		g.dispose();
		this.setIcon(new ImageIcon(img));
		
		return this;
	}
	
}
