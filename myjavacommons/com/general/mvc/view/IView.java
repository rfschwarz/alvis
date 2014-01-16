package com.general.mvc.view;

import javax.swing.*;

import com.general.mvc.windowManaging.*;

public interface IView extends IDisplayable{
  public void save();
  public boolean verify();
  public JPanel getButtonPanel();

}
