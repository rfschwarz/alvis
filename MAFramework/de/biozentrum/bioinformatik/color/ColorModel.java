/*
 * Created on 16.12.2004
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package de.biozentrum.bioinformatik.color;

import java.awt.Color;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Hashtable;
import java.util.Iterator;


/**
 * @author pseibel
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class ColorModel implements Serializable {
	protected Hashtable<Object,Color> colorMap;
	protected transient ArrayList<ColorModelListener> listeners;
	
	public ColorModel() {
		colorMap = new Hashtable<Object,Color>();
		listeners = new ArrayList<ColorModelListener>();
	}
	
	public void addColorModelListener( ColorModelListener listener ) {
		listeners.add( listener );
	}
	
	public void removeColorModelListener( ColorModelListener listener ) {
		listeners.remove( listener );
	}
	
	protected void fireColorModelEvent( ColorChangedEvent e ) {
		Iterator<ColorModelListener> iterator = listeners.iterator();
		while ( iterator.hasNext() ) {
			iterator.next().colorModelChanged( e );
		}
	}
	
	private void readObject(
		     ObjectInputStream aInputStream
		   ) throws ClassNotFoundException, IOException {
		     //always perform the default de-serialization first
		     aInputStream.defaultReadObject();
		     listeners = new ArrayList<ColorModelListener>();
	}
}
