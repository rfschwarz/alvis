package de.biozentrum.bioinformatik.alignment;

import java.awt.Rectangle;

import de.biozentrum.bioinformatik.alignment.policy.AlignmentEditPolicy;

public class DefaultEditPolicy implements AlignmentEditPolicy {

	private MultipleAlignment alignment;
	
        @Override
	public void setAlignment(MultipleAlignment alignment) {
		this.alignment = alignment;
	}

        @Override
	public boolean canInsert(char c, Rectangle rect) {
		return ( c == this.alignment.getAlphabet().getGapSymbol().toChar() );
	}

        @Override
	public boolean canDelete(Rectangle rect) {
		return true;
	}

}
