/*
 * Created on 17.04.2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package de.biozentrum.bioinformatik.sequence;

import java.util.ArrayList;



/**
 * @author pseibel
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public class SequenceAlphabet {
	public static SequenceAlphabet NUCLEOTIDES;
	public static SequenceAlphabet AMINOACIDS;
	public static SequenceAlphabet RNA;
	public static SequenceAlphabet RNA_STRUCTURE;
	
	private ArrayList<Character> list;
	
	static {
		NUCLEOTIDES = new SequenceAlphabet();
		NUCLEOTIDES.addCharacter( new Character( 'A' ) );
		NUCLEOTIDES.addCharacter( new Character( 'T' ) );
		NUCLEOTIDES.addCharacter( new Character( 'G' ) );
		NUCLEOTIDES.addCharacter( new Character( 'C' ) );
		
		RNA = new SequenceAlphabet();
		RNA.addCharacter( new Character( 'A' ) );
		RNA.addCharacter( new Character( 'U' ) );
		RNA.addCharacter( new Character( 'G' ) );
		RNA.addCharacter( new Character( 'C' ) );
		
		RNA_STRUCTURE = new SequenceAlphabet();
		RNA_STRUCTURE.addCharacter( new Character( '.' ) );
		RNA_STRUCTURE.addCharacter( new Character( '(' ) );
		RNA_STRUCTURE.addCharacter( new Character( ')' ) );

		
		AMINOACIDS = new SequenceAlphabet();
		AMINOACIDS.addCharacter( new Character( 'A' ) );
		AMINOACIDS.addCharacter( new Character( 'C' ) );
		AMINOACIDS.addCharacter( new Character( 'D' ) );
		AMINOACIDS.addCharacter( new Character( 'E' ) );
		AMINOACIDS.addCharacter( new Character( 'F' ) );
		AMINOACIDS.addCharacter( new Character( 'G' ) );
		AMINOACIDS.addCharacter( new Character( 'H' ) );
		AMINOACIDS.addCharacter( new Character( 'I' ) );
		AMINOACIDS.addCharacter( new Character( 'K' ) );
		AMINOACIDS.addCharacter( new Character( 'L' ) );
		AMINOACIDS.addCharacter( new Character( 'M' ) );
		AMINOACIDS.addCharacter( new Character( 'N' ) );
		AMINOACIDS.addCharacter( new Character( 'P' ) );
		AMINOACIDS.addCharacter( new Character( 'Q' ) );
		AMINOACIDS.addCharacter( new Character( 'R' ) );
		AMINOACIDS.addCharacter( new Character( 'S' ) );
		AMINOACIDS.addCharacter( new Character( 'T' ) );
		AMINOACIDS.addCharacter( new Character( 'U' ) );
		AMINOACIDS.addCharacter( new Character( 'V' ) );
		AMINOACIDS.addCharacter( new Character( 'W' ) );
		AMINOACIDS.addCharacter( new Character( 'Y' ) );
		
		AMINOACIDS.addCharacter( new Character( 'X' ) );
	}
	
	
	public SequenceAlphabet() {
		list = new ArrayList<Character>();
	}
	
	public void addCharacter( Character o ) {
		if ( !list.contains( o ) ) {
			list.add( o );
		}
	}
	
	public int indexOf( Character o ) {
		return list.indexOf( o );
	}
	
	public Character characterAt( int index ) {
		return list.get( index );
	}
	
	public int size() {
		return list.size();
	}
	
}
