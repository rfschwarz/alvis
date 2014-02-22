/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.actions;

import alvis.AlvisDataModel;
import gui.MainFrame;
import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.AbstractAction;
import javax.swing.JCheckBoxMenuItem;
import org.phylowidget.PhyloTree;
import org.phylowidget.alvis.PhyloWidgetManager;
import org.phylowidget.alvis.PhyloWidgetWrapper;
/**
 *
 * @author Roland Schwarz (rfs32@cam.ac.uk)
 */
public class ActionViewTree extends AbstractAction implements WindowListener, PropertyChangeListener{
	PhyloWidgetWrapper phyloWidget;
	private MainFrame mainFrame;
	private AlvisDataModel dataModel;
	
	public ActionViewTree(AlvisDataModel model, MainFrame mainFrame) {
		super("Tree");
		this.mainFrame = mainFrame;
		this.dataModel = model;
		putValue(SELECTED_KEY, phyloWidget!=null && phyloWidget.isVisible());
		this.dataModel.addPropertyChangeListener(AlvisDataModel.PROPERTY_TREE, this);
		setEnabled(this.dataModel.getTree()!=null);
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		boolean show=true;
		if (e.getSource() instanceof JCheckBoxMenuItem) {
			JCheckBoxMenuItem mnu = (JCheckBoxMenuItem)e.getSource();
			show = mnu.isSelected();
		}
		if (show){
			showPhyloWidget();
		} else {
			hidePhyloWidget();
		}
	}

	private void createPhyloWidget() {
		phyloWidget = PhyloWidgetManager.createPhyloWidgetWrapper();
		phyloWidget.setLocation(mainFrame.getX()+mainFrame.getWidth(), mainFrame.getY());
		phyloWidget.setSize(mainFrame.getHeight(), 800);
		phyloWidget.addWindowListener(this);
	}
	
	private void showPhyloWidget() {
		if (phyloWidget==null){
			createPhyloWidget();
		}
		phyloWidget.setVisible(true);
	}
	
	private void hidePhyloWidget() {
		phyloWidget.setVisible(false);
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

	@Override
	public void propertyChange(PropertyChangeEvent evt) {
		if (this.dataModel.getTree()!=null){
			setEnabled(true);
			if (phyloWidget==null) {
				createPhyloWidget();
			}
			if (!phyloWidget.isVisible()){
				showPhyloWidget();
				putValue(SELECTED_KEY, true);
			}
//			phyloWidget.setSequences(dataModel.getAlignment());
			phyloWidget.setTree(this.dataModel.getTree());
			phyloWidget.update();
			phyloWidget.getUI().zoomToFull();
		} else {
			if (phyloWidget!=null && phyloWidget.isVisible()){
				hidePhyloWidget();
				putValue(SELECTED_KEY, false);
			}
			setEnabled(false);
		}
	}
	
}
