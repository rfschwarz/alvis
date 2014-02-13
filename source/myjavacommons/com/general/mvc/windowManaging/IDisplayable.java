package com.general.mvc.windowManaging;

import java.awt.*;

public interface IDisplayable {
  public Component getGraphicalRepresentation();
  public String getTitle();
  public void closing();
}
