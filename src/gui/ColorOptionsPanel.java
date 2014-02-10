/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import alvis.Alvis;
import com.dictiography.collections.IndexedNavigableMap;
import com.dictiography.collections.IndexedTreeMap;
import com.general.containerModel.impl.MapListenerDecorator;
import com.general.mvc.view.IView;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JPanel;
import javax.swing.border.EtchedBorder;

/**
 *
 * @author rfs
 */
public class ColorOptionsPanel extends JPanel implements IView, ActionListener{
	JPanel groupColorPanel;
	JColorChooser colorChooser;
	
	private IndexedNavigableMap<Integer, Color> groupColors;
	public ColorOptionsPanel(Map<Integer, Color> groupColors) {
		this.groupColors = new IndexedTreeMap<>();
		this.groupColors.putAll(groupColors);
		init();
	}
	
	private void init() {
		this.setLayout(new BorderLayout());
		groupColorPanel = new JPanel(new GridLayout(0,1));
		groupColorPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createEtchedBorder(EtchedBorder.LOWERED),"Group colors"));
		for (Integer group:groupColors.keySet()) {
			((GridLayout)groupColorPanel.getLayout()).setRows(((GridLayout)groupColorPanel.getLayout()).getRows()+1);
			JButton cmd = new JButton(String.valueOf(group+1));
			cmd.setActionCommand(String.valueOf(group));
			cmd.addActionListener(this);
			cmd.setBackground(groupColors.get(group));
			groupColorPanel.add(cmd);
		}
		this.add(groupColorPanel, BorderLayout.CENTER);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		JButton cmd = (JButton)e.getSource();
		Color selectedColor = JColorChooser.showDialog(this, "Choose color for group " + cmd.getText() + ":", cmd.getBackground());
		if (selectedColor!=null) {
			cmd.setBackground(selectedColor);
			Integer group = Integer.valueOf(e.getActionCommand());
			groupColors.put(group, selectedColor);
		}
	}

	@Override
	public void save() {
		MapListenerDecorator.getInstance(Alvis.getInstance().getDataModel().getGroupColors()).putAll(groupColors);
	}

	@Override
	public boolean verify() {
		return true;
	}

	@Override
	public JPanel getButtonPanel() {
		return null;
	}

	@Override
	public Component getGraphicalRepresentation() {
		return this;
	}

	@Override
	public String getTitle() {
		return "Color options:";
	}

	@Override
	public void closing() {
		
	}

}
