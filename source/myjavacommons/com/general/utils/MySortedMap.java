package com.general.utils;

import java.util.SortedMap;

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
public interface MySortedMap<K,V> extends SortedMap<K,V>{
  public K getKey(Object key);
  public MySortedMap<K,V> subMap(K from, K to);
  public MySortedMap<K,V> headMap(K element);
  public MySortedMap<K,V> tailMap(K element);
}
