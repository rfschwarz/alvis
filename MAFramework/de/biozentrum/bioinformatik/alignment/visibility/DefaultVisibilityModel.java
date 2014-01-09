package de.biozentrum.bioinformatik.alignment.visibility;

import java.util.ArrayList;

public class DefaultVisibilityModel implements AlignmentVisibilityModel {

	protected ArrayList<AlignmentVisibilityListener> listeners;
	
	public DefaultVisibilityModel() {
		listeners = new ArrayList<AlignmentVisibilityListener>();
	}
	
	public void addVisibilityListener(AlignmentVisibilityListener listener) {
		listeners.add( listener );
	}

	public void removeVisibilityListener(AlignmentVisibilityListener listener) {
		listeners.remove( listener );
	}

	protected void fireVisibilityChangedEvent( AlignmentVisibiltyChangedEvent e ) {
		for ( AlignmentVisibilityListener listener : listeners ) {
			listener.visibiltyChanged( e );
		}
	}
	
	public boolean isVisible(int sequence, int column) {
		return true;
	}

}
