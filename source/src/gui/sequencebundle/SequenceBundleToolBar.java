/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.sequencebundle;

import com.general.gui.controls.NumericTextField;
import com.general.gui.noia.NoiaIconRepository;
import gui.sequencebundle.event.GridPoint;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JButton;
import javax.swing.JToolBar;

/**
 *
 * @author Roland Schwarz <rfs32@cam.ac.uk>
 */
public class SequenceBundleToolBar extends JToolBar{
	private JButton cmdAllLeft;
	private JButton cmdAllRight;
	private JButton cmdLeft;
	private JButton cmdRight;
	private JButton cmdGoto;
	private NumericTextField txtGoto;
	private JSequenceBundle bundle;
	public SequenceBundleToolBar(JSequenceBundle bundle) {
		this.bundle=bundle;
		init();
	}

	private void init() {
		cmdAllLeft = new JButton(NoiaIconRepository.createImageIcon(NoiaIconRepository.Images.IMG_16X16_ACTIONS_2LEFTARROW_PNG));
		cmdAllLeft.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				bundle.scrollRectToVisible(new Rectangle(0, 0, 1, 1));
			}
		});
		cmdAllRight = new JButton(NoiaIconRepository.createImageIcon(NoiaIconRepository.Images.IMG_16X16_ACTIONS_2RIGHTARROW_PNG));
		cmdAllRight.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				bundle.scrollRectToVisible(new Rectangle(bundle.getWidth()-1, 0, 1, 1));
			}
		});
		cmdLeft = new JButton(NoiaIconRepository.createImageIcon(NoiaIconRepository.Images.IMG_16X16_ACTIONS_1LEFTARROW_PNG));
		cmdLeft.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Rectangle rect = bundle.getVisibleRect();
				rect.x-=100;
				rect.width=1;
				bundle.scrollRectToVisible(rect);
			}
		});
		cmdRight = new JButton(NoiaIconRepository.createImageIcon(NoiaIconRepository.Images.IMG_16X16_ACTIONS_1RIGHTARROW_PNG));
		cmdRight.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Rectangle rect = bundle.getVisibleRect();
				rect.x-=100;
				rect.width=1;
				bundle.scrollRectToVisible(rect);
			}
		});
		cmdGoto = new JButton("Goto:");
		cmdGoto.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				try{
					int column = Integer.valueOf(txtGoto.getText())-1;
					Rectangle rect = bundle.getVisibleRect();
					Point p = bundle.gridToPixel(new GridPoint(column,0));
					rect.x=p.x;
					rect.width=(rect.width-bundle.getBundleIndent())/2;
					bundle.scrollRectToVisible(rect);
					bundle.getGridSelectionModel().clearSelection();
					bundle.getGridSelectionModel().addColSelectionInterval(column, column);
				} catch (NumberFormatException ex){}
			}
		});
		
		txtGoto = new NumericTextField(10);
		txtGoto.setMaximumValue(bundle.getAlignment().getLength());
		txtGoto.setMinimumValue(1);
		txtGoto.setValueType(NumericTextField.INTEGER);
		txtGoto.addKeyListener(new KeyAdapter() {

			@Override
			public void keyReleased(KeyEvent e) {
				if (e.getKeyCode()==KeyEvent.VK_ENTER) {
					cmdGoto.doClick();
				}
			}
			
		});
		this.add(cmdAllLeft);
		this.add(cmdLeft);
		this.add(cmdRight);
		this.add(cmdAllRight);
		this.add(new Separator());
		this.add(cmdGoto);
		this.add(txtGoto);
	}
	
}
