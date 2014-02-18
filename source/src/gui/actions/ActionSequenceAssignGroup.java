/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.Alvis;
import com.general.containerModel.impl.MapListenerDecorator;
import de.biozentrum.bioinformatik.sequence.Sequence;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.Icon;
import javax.swing.JList;
import javax.swing.ListSelectionModel;
import res.AlvisResources;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionSequenceAssignGroup extends AbstractAction{
	private final int group;
	private final JList<Sequence> list;
	private final Color color;
	

	public ActionSequenceAssignGroup(JList<Sequence> list, int group, Color color) {
		this.group=group;
		this.list=list;
		this.color=color;
		putValue(NAME, String.valueOf(group+1));
		putValue(SMALL_ICON, AlvisResources.createColoredSquare(12, color));	
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		MapListenerDecorator<Sequence, Integer> map = MapListenerDecorator.getInstance(Alvis.getInstance().getDataModel().getSequenceGroups());
		map.setValueIsAdjusting(true);
		for (Sequence seq:list.getSelectedValuesList()) {
			map.put(seq, group);
		}
		map.setValueIsAdjusting(false);
	}
	
	
	
}
