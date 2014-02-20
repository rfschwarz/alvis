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
import java.awt.event.ActionEvent;
import java.util.Map;
import javax.swing.AbstractAction;
import javax.swing.JList;
import res.AlvisResources;

/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionSequenceAssignGroup extends AbstractAction{
	private final int group;
	private final JList<Sequence> list;
	private final Color color;
	private Map<Sequence, Integer> sequenceGroups;
	

	public ActionSequenceAssignGroup(Map<Sequence, Integer> sequenceGroups, JList<Sequence> list, int group, Color color) {
		this.sequenceGroups = sequenceGroups;
		this.group=group;
		this.list=list;
		this.color=color;
		putValue(NAME, String.valueOf(group+1));
		putValue(SMALL_ICON, AlvisResources.createColoredSquare(12, color));	
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		MapListenerDecorator<Sequence, Integer> map = MapListenerDecorator.getInstance(sequenceGroups);
		map.setValueIsAdjusting(true);
		for (Sequence seq:list.getSelectedValuesList()) {
			map.put(seq, group);
		}
		map.setValueIsAdjusting(false);
	}
	
	
	
}
