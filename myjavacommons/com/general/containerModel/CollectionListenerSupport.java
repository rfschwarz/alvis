/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.general.containerModel;

import java.util.Collection;
import java.util.Collections;
import javax.swing.event.EventListenerList;

/**
 * This class provides support to equip a Collection with listener support. 
 * Any new collection (or any Object) can redirect add, remove and fire methods to this support class.
 * 
 * @author rfs
 */
public class CollectionListenerSupport<E> {
	EventListenerList listenerList = new EventListenerList();
	private Object source;
	
	public CollectionListenerSupport(Object source) {
		this.source=source;
	}
	
  // add and remove listener methods
  public void addCollectionListener(CollectionListener<E> l) {
    listenerList.add(CollectionListener.class,l);
  }

  public void removeCollectionListener(CollectionListener<E> l) {
    listenerList.remove(CollectionListener.class,l);
  }

// fire... methods
  public void fireItemChanged(E item) {
    CollectionEvent<E> e=new CollectionEvent<>(source,Collections.singleton(item));
    CollectionListener[] listeners=listenerList.getListeners(CollectionListener.class);
    for (CollectionListener l:listeners) {
      l.itemChanged(e);
    }
  }

  public void fireItemAdded(E item) {
    fireItemAdded(Collections.singleton(item));
  }

  public void fireItemAdded(Collection<E> items) {
    CollectionEvent<E> e=new CollectionEvent<>(source,items);
    CollectionListener[] listeners=listenerList.getListeners(CollectionListener.class);
    for (CollectionListener l:listeners) {
      l.itemAdded(e);
    }
  }

  public void fireItemRemoved(E item) {
    fireItemRemoved(Collections.singleton(item));
  }

  public void fireItemRemoved(Collection<E> items) {
    CollectionEvent<E> e=new CollectionEvent<E>(source,items);
    CollectionListener[] listeners=listenerList.getListeners(CollectionListener.class);
    for (CollectionListener l:listeners) {
      l.itemRemoved(e);
    }
  }
  
	
}
