package com.general.mvc.view;

import javax.swing.*;


public interface IView extends IDisplayable{
  public void save();
  public boolean verify();
  public JPanel getButtonPanel();

}
