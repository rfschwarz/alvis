package com.general.containerModel;

import java.util.EventObject;
import java.util.Collection;

/**
 * <p>Title: YANA - Yet Another Network Analyzer</p>
 *
 * <p>Description: </p>
 *
 * <p>Copyright: Copyright (c) 2005</p>
 *
 * <p>Company: Dep. of Bioinformatics, University Wuerzburg</p>
 *
 * @author not attributable
 * @version 0.8
 */
public class CollectionEvent<S> extends EventObject {
  private Collection<S> changedElements;

  public CollectionEvent(ListenableCollection<S> source, Collection<S> changedElements) {
    super(source);
    this.changedElements=changedElements;
  }

  public ListenableCollection<S> getSource() {
    return (ListenableCollection<S>)super.getSource();
  }

  public Collection<S> getChangedElements() {
    return changedElements;
  }
}
