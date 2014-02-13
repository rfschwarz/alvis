package de.biozentrum.bioinformatik.alignment.visibility;

import java.awt.Rectangle;
import java.util.ArrayList;

import de.biozentrum.bioinformatik.alignment.MultipleAlignment;
import de.biozentrum.bioinformatik.alignment.events.AlignmentChangedEvent;
import de.biozentrum.bioinformatik.alignment.events.AlignmentListener;
import de.biozentrum.bioinformatik.alignment.events.AlignmentStructureChangedEvent;
import de.biozentrum.bioinformatik.alignment.events.MAEvent.MAEventType;
import de.biozentrum.bioinformatik.alignment.visibility.AlignmentVisibiltyChangedEvent.Visibility;

public class SequenceVisibilityModel extends DefaultVisibilityModel implements AlignmentListener {
	
	private MultipleAlignment alignment;
	private ArrayList<Boolean> mask;
	
	public SequenceVisibilityModel( MultipleAlignment alignment ) {
		super();
		this.alignment = alignment;
		alignment.addAlignmentListener( this);
		mask = new ArrayList<Boolean>( alignment.getSequenceCount() );
		for ( int i = 0; i < alignment.getSequenceCount(); i++ ) {
			mask.add( true );
		}
	}
	
	private void setVisibility( int from, int to, boolean b ) {
		for ( int i = from; i <= to; i++ ) {
			mask.set( i, b);
		}
	}
	
	public void show( int from, int to ) {
		setVisibility( from, to, true);
		Rectangle r = new Rectangle( 0, from, alignment.length(), to - from + 1 );
		fireVisibilityChangedEvent( new AlignmentVisibiltyChangedEvent( this, r, Visibility.VISIBLE ) );
	}
	
	public void hide( int from, int to ) {
		setVisibility( from, to, false);
		Rectangle r = new Rectangle( 0, from, alignment.length(), to - from + 1 );
		fireVisibilityChangedEvent( new AlignmentVisibiltyChangedEvent( this, r, Visibility.HIDDEN ) );
	}
	
	public boolean isVisible(int sequence, int column) {
		return mask.get(sequence);
	}

	public void alignmentChanged(AlignmentChangedEvent e) {
		// TODO Auto-generated method stub
		
	}

	public void alignmentStructureChanged(AlignmentStructureChangedEvent e) {
		if ( e.getType() == MAEventType.INSERT) {
			for ( int i = e.getFirstPos(); i <= e.getLastPos(); i++) {
				mask.add( e.getFirstPos(), true);
			}
		}
		else if ( e.getType() == MAEventType.DELETE) {
			for ( int i = e.getFirstPos(); i <= e.getLastPos(); i++) {
				mask.remove( e.getFirstPos());
			}
		}
	}
	
}
