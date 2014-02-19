/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import java.awt.event.ActionEvent;
import javax.swing.AbstractAction;
import javax.swing.JCheckBoxMenuItem;
import org.phylowidget.alvis.PhyloWidgetManager;
import org.phylowidget.alvis.PhyloWidgetWrapper;
import alvis.Alvis;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import javax.swing.JFrame;
/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionViewTree extends AbstractAction implements WindowListener{
	PhyloWidgetWrapper phyloWidget;
	
	public ActionViewTree() {
		super("Tree");
		putValue(SELECTED_KEY, phyloWidget!=null && phyloWidget.isVisible());
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		if (phyloWidget==null){
			phyloWidget = PhyloWidgetManager.createPhyloWidgetWrapper();
		}
		boolean show=true;
		if (e.getSource() instanceof JCheckBoxMenuItem) {
			JCheckBoxMenuItem mnu = (JCheckBoxMenuItem)e.getSource();
			show = mnu.isSelected();
		}
		phyloWidget.setVisible(show);
		JFrame mainFrame = Alvis.getInstance().getMainFrame();
		phyloWidget.setLocation(mainFrame.getX()+mainFrame.getWidth(), mainFrame.getY());
		phyloWidget.setSize(mainFrame.getHeight(), 800);
		phyloWidget.addWindowListener(this);
	}

	@Override
	public void windowOpened(WindowEvent e) {
	}

	@Override
	public void windowClosing(WindowEvent e) {
		putValue(SELECTED_KEY, false);		
	}

	@Override
	public void windowClosed(WindowEvent e) {
		putValue(SELECTED_KEY, false);
	}

	@Override
	public void windowIconified(WindowEvent e) {
	}

	@Override
	public void windowDeiconified(WindowEvent e) {
	}

	@Override
	public void windowActivated(WindowEvent e) {
	}

	@Override
	public void windowDeactivated(WindowEvent e) {
	}
	
}
