/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package com.general.containerModel.impl;

import com.dictiography.collections.IndexedNavigableMap;
import com.general.containerModel.CollectionListener;
import com.general.containerModel.CollectionListenerSupport;
import com.general.containerModel.ListenableCollection;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedMap;

/**
 *
 * @author rfs
 */
public class MapListenerDecorator<E,F> implements Map<E,F>, ListenableCollection<E> {
	protected final CollectionListenerSupport<E> cls;
	private final Map<E,F> map;
	protected static final Map<Integer, MapListenerDecorator> instanceMap = new HashMap<>();

	public MapListenerDecorator(Map<E,F> map) {
		this.cls=new CollectionListenerSupport<>(this);
		this.map = map;
	}
	
	public static MapListenerDecorator getInstance(Map map) {
		int id = System.identityHashCode(map);
		MapListenerDecorator instance = instanceMap.get(id);
		if (instance==null){
			instance = new MapListenerDecorator(map);
			instanceMap.put(id, instance);
		}
		return instance;
	}
	
	@Override
	public Set<E> keySet() {
		return map.keySet();
	}

	@Override
	public Collection<F> values() {
		return map.values();
	}

	@Override
	public Set<Entry<E, F>> entrySet() {
		return map.entrySet();
	}

	@Override
	public int size() {
		return map.size();
	}

	@Override
	public boolean isEmpty() {
		return map.isEmpty();
	}

	@Override
	public boolean containsKey(Object key) {
		return map.containsKey(key);
	}

	@Override
	public boolean containsValue(Object value) {
		return map.containsValue(value);
	}

	@Override
	public F get(Object key) {
		return map.get(key);
	}

	@Override
	public F put(E key, F value) {
		F retval = map.put(key, value);
		if (retval==null) { //new entry
			cls.fireItemAdded(key);
		} else {
			cls.fireItemChanged(key);
		}
		return retval;
	}

	@Override
	public F remove(Object key) {
		F retval = map.remove(key);
		if (retval!=null){
			cls.fireItemRemoved((E)key);
		}
		return retval;
	}

	@Override
	public void putAll(Map<? extends E, ? extends F> m) {
		for (Entry<? extends E,? extends F> entry:m.entrySet()) {
			this.put(entry.getKey(), entry.getValue());
			// this will fire the appropriate events
		}
	}

	@Override
	public void clear() {
		for (Entry<E,F> entry:map.entrySet()){
			remove(entry.getKey());
			// this will fire the appropriate events
		}
	}

	@Override
	public void addCollectionListener(CollectionListener<E> l){
		cls.addCollectionListener(l);
	}
	
	@Override
	public void removeCollectionListener(CollectionListener<E> l){
		cls.removeCollectionListener(l);
	}
	
}
