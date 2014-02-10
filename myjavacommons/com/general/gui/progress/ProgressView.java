package com.general.gui.progress;

import javax.swing.JPanel;
import com.general.mvc.view.IView;
import java.awt.Component;
import java.awt.BorderLayout;
import javax.swing.JProgressBar;
import javax.swing.JLabel;
import java.awt.FlowLayout;
import java.awt.*;
import com.general.gui.*;


/**
 * <p>Title: YANA - Yet Another Network Analyzer</p>
 *
 * <p>Description: </p>
 *
 * <p>Copyright: Copyright (c) 2005</p>
 *
 * <p>Company: Dep. of Bioinformatics, University Wuerzburg</p>
 *
 * @author Roland Schwarz
 * @version 0.8
 */
public class ProgressView extends JPanel implements IView, ProgressListener{
  GridBagLayout layout = new GridBagLayout();
  JProgressBar progressBar = new JProgressBar();
  JLabel lblStatusText = new JLabel();
  Progressable model=null;

  public ProgressView(Progressable subject) {
	setModel(subject);  
	init();
	update(null);
  }
  
  public ProgressView() {
	  this.model=null;
	  init();
	  update(null);
  }

  public Component getGraphicalRepresentation() {
    return this;
  }

  public String getTitle() {
    return model.toString();
  }

  public void closing() {
    this.model.removeProgressListener(this);
  }

  public void save() {
  }

  public boolean verify() {
    return false;
  }

  public JPanel getButtonPanel() {
    return null;
  }

  private void init() {
    this.setLayout(layout);
    progressBar.setStringPainted(true);
    this.add(lblStatusText, new GridBagConstraints(0,0,1,1,0.0,0.0,GridBagConstraints.WEST,GridBagConstraints.NONE,new Insets(0,5,0,5),0,0));
    this.add(progressBar, new GridBagConstraints(1,0,1,1,1.0,0.0,GridBagConstraints.WEST,GridBagConstraints.HORIZONTAL,new Insets(0,5,0,5),0,0));
  }

  private void updateProgress(ProgressEvent e) {
		if (e!=null) {
			lblStatusText.setText(model.getStatusText());
			progressBar.setStringPainted(!model.isIndeterminate());
			progressBar.setIndeterminate(model.isIndeterminate());
			this.setVisible(model.getState()==Progressable.STATE_RUNNING);
			this.revalidate();
			this.repaint();
		} else {
			lblStatusText.setText("");
			progressBar.setStringPainted(false);
			progressBar.setIndeterminate(true);
			this.setVisible(false);
		}
  }

  @Override
  public void progressChanged(ProgressEvent e) {
    updateProgress(e);
  }

	/**
	 * @return the model
	 */
	public Progressable getModel() {
		return model;
	}

	/**
	 * @param model the model to set
	 */
	public void setModel(Progressable model) {
		if (model!=this.model && this.model!=null) {
			this.model.removeProgressListener(this);
		}
		
		this.model = model;
		progressBar.setModel(model);
		
		if (this.model!=null) {
			this.model.addProgressListener(this);
		}
		updateProgress(null);
	}

}
