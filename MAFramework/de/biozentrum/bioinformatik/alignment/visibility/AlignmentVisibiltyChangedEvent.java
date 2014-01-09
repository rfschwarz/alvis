package de.biozentrum.bioinformatik.alignment.visibility;

import java.awt.Rectangle;
import java.util.EventObject;

public class AlignmentVisibiltyChangedEvent extends EventObject {
	
	enum Visibility {
		VISIBLE,
		HIDDEN
	}
	
	private Visibility visibility;
	private Rectangle rect;
	
	public AlignmentVisibiltyChangedEvent(Object source, Rectangle rect, Visibility v ) {
		super(source);
		this.rect = rect;
		this.visibility = v;
	}
	
	public Visibility getVisibility() {
		return visibility;
	}
	
	public Rectangle getRectangle() {
		return rect;
	}

}
