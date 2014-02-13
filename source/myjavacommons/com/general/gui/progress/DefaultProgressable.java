package com.general.gui.progress;

import javax.swing.DefaultBoundedRangeModel;
import javax.swing.event.EventListenerList;
import javax.swing.SwingUtilities;
import com.general.Log;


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
public class DefaultProgressable extends DefaultBoundedRangeModel implements Progressable{
  private EventListenerList listenerList=new EventListenerList();
  private String statusText="";
  private boolean indeterminate=false;
  private int state=Progressable.STATE_IDLE;

  public DefaultProgressable() {
    this("");
  }

  public DefaultProgressable(String statusText) {
    this(statusText,true);
  }

  public DefaultProgressable(String statusText, boolean indeterminate) {
    setStatusText(statusText);
    setIndeterminate(indeterminate);
  }

  public String getStatusText() {
    return statusText;
  }

  public void setStatusText(String text) {
    this.statusText=text;
    fireProgressChanged();
  }

  public void addProgressListener(ProgressListener l) {
    listenerList.add(ProgressListener.class,l);
  }

  public void removeProgressListener(ProgressListener l) {
    listenerList.remove(ProgressListener.class,l);
  }

  protected void fireProgressChanged() {
    final ProgressEvent e=new ProgressEvent(this);
    final ProgressListener[] listeners=listenerList.getListeners(ProgressListener.class);

    if (!SwingUtilities.isEventDispatchThread()) {
      SwingUtilities.invokeLater(new Runnable() {
        public void run() {
          for (ProgressListener l:listeners)
            l.progressChanged(e);
        }
      });
    } else {
      for (ProgressListener l:listeners)
        l.progressChanged(e);
    }
  }

  public boolean isIndeterminate() {
    return this.indeterminate;
  }

  public void setIndeterminate(boolean flag) {
    this.indeterminate=flag;
    fireProgressChanged();
  }

	@Override
	public int getState() {
		return state;
	}
	
	public void setState(int state) {
		this.state=state;
		fireProgressChanged();
	}
}
