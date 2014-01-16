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
  private Progressable subject=null;

  public ProgressView(Progressable subject) {
    this.subject=subject;
    this.subject.addProgressListener(this);
    progressBar.setModel(subject);
    try {
      jbInit();
    } catch (Exception ex) {
      ex.printStackTrace();
    }
    update();
  }

  public Component getGraphicalRepresentation() {
    return this;
  }

  public String getTitle() {
    return subject.toString();
  }

  public void closing() {
    this.subject.removeProgressListener(this);
  }

  public void save() {
  }

  public boolean verify() {
    return false;
  }

  public JPanel getButtonPanel() {
    return null;
  }

  private void jbInit() throws Exception {
    this.setLayout(layout);
    progressBar.setStringPainted(true);
    this.add(lblStatusText, new GridBagConstraints(0,0,1,1,0.0,0.0,GridBagConstraints.WEST,GridBagConstraints.NONE,new Insets(0,5,0,5),0,0));
    this.add(progressBar, new GridBagConstraints(1,0,1,1,1.0,0.0,GridBagConstraints.WEST,GridBagConstraints.HORIZONTAL,new Insets(0,5,0,5),0,0));
  }

  private void update() {
    lblStatusText.setText(subject.getStatusText());
    progressBar.setStringPainted(!subject.isIndeterminate());
    progressBar.setIndeterminate(subject.isIndeterminate());
  }

  public void progressChanged(ProgressEvent e) {
    update();
  }

}
