package com.general.containerModel;

import java.util.Comparator;

import com.general.utils.MyTreeSet;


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
public class SortedNameableSet<T extends Nameable> extends MyTreeSet<T> implements FastNameSearch<T>{
  private static final Comparator comparator=new NameableComparator();

  public SortedNameableSet() {
    super(comparator);
  }

  public T findByName(String name) {
    T rea=get(name);
    return rea;
  }


}
