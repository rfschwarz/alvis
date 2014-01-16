package com.general.gui.panels;

import java.awt.*;
import javax.swing.*;
import com.general.utils.*;

/**
 * <p>Title: </p>
 * <p>Description: </p>
 * <p>Copyright: Copyright (c) 2004</p>
 * <p>Company: </p>
 * @author not attributable
 * @version 1.0
 */

public class BackgroundPanel extends JPanel {
  private Image backgroundImage=null;

  public BackgroundPanel() {
  }

  public BackgroundPanel(boolean isDoubleBuffered) {
    super(isDoubleBuffered);
  }

  public BackgroundPanel(LayoutManager layout) {
    super(layout);
  }

  public BackgroundPanel(LayoutManager layout, boolean isDoubleBuffered) {
    super(layout, isDoubleBuffered);
  }

  public BackgroundPanel(Image bgImage) {
    setBackgroundImage(bgImage);
  }

  public BackgroundPanel(boolean isDoubleBuffered,Image bgImage) {
    super(isDoubleBuffered);
    setBackgroundImage(bgImage);
  }

  public BackgroundPanel(LayoutManager layout,Image bgImage) {
    super(layout);
    setBackgroundImage(bgImage);
  }

  public BackgroundPanel(LayoutManager layout, boolean isDoubleBuffered,Image bgImage) {
    super(layout, isDoubleBuffered);
    setBackgroundImage(bgImage);
  }

  /**
   * Paints this component.
   *
   * @param g the graphics context to use for painting
   * @todo Implement this java.awt.Component method
   */
  public void paintComponent(Graphics g) {
    super.paintComponent(g);
    if (backgroundImage!=null) {
      g.drawImage(backgroundImage, 0, 0, getWidth(),getHeight(),this);
    }
  }

  public Image getBackgroundImage() {
    return backgroundImage;
  }
  public void setBackgroundImage(Image backgroundImage) {
    this.backgroundImage = backgroundImage;
    setPreferredSize(new Dimension(backgroundImage.getWidth(this),backgroundImage.getHeight(this)));
  }
}
