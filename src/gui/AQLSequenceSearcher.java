/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui;

import com.general.Range;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.aql.AQLParser;
import gui.aql.AQLPrintVisitor;
import gui.aql.ASTStart;
import gui.aql.ParseException;
import gui.aql.SimpleNode;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author rfs
 */
public class AQLSequenceSearcher implements ISequenceSearcher{
	List<Sequence> sequences;
	boolean matchingSubstring;
	private List<List<Range<Integer>>> sequenceHits;
	private String searchString;
	private ASTStart root;

	public AQLSequenceSearcher(List<Sequence> sequences) {
		this.sequences = sequences;
	}
	

	@Override
	public boolean isMatchingSubstring() {
		return this.matchingSubstring;
	}

	@Override
	public void setMatchingSubstring(boolean ms) {
		this.matchingSubstring = ms;
	}

	@Override
	public List<List<Range<Integer>>> getSequenceHits() {
		return this.sequenceHits;
	}

	@Override
	public String getSearchString() {
		return this.searchString;
	}

	@Override
	public void setSearchString(String expression) throws ParseException{
		this.searchString = expression;
		AQLParser parser = new AQLParser(new java.io.StringReader(this.searchString));
		root = (ASTStart) parser.Start();
		//root.dump(">");
		AQLPrintVisitor visitor = new AQLPrintVisitor();
		visitor.visit(root, null);
	}

	@Override
	public int[] search() {
		return new int[0];
	}
	
}
