/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.aql;

import com.general.Range;
import de.biozentrum.bioinformatik.sequence.Sequence;
import gui.RegexpSequenceSearcher;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author rfs
 */
public class AQLSelectionVisitor implements AQLParserVisitor {
	private final List<Range<Integer>> sequenceHits = new ArrayList<>(); // list of regions	

	@Override
	public Object visit(SimpleNode node, Sequence data) {
		throw new RuntimeException("Visit SimpleNode");
	}

	@Override
	public Object visit(ASTStart node, Sequence data) {
		boolean child = (Boolean) node.jjtGetChild(0).jjtAccept(this, data);
		return(child);
	}

	@Override
	public Object visit(ASTTerm node, Sequence data) {
		// OR ||
		boolean left = (Boolean) node.jjtGetChild(0).jjtAccept(this, data);
		boolean right = (Boolean) node.jjtGetChild(1).jjtAccept(this, data);
		return left || right;
	}

	@Override
	public Object visit(ASTPrime node, Sequence data) {
		// AND &&
		boolean left = (Boolean) node.jjtGetChild(0).jjtAccept(this, data);
		boolean right = (Boolean) node.jjtGetChild(1).jjtAccept(this, data);
		return left && right;
	}

	@Override
	public Object visit(ASTOpNot node, Sequence data) {
		return !(Boolean)node.jjtGetChild(0).jjtAccept(this, data);
	}

	@Override
	public Object visit(ASTQuery node, Sequence data) {
		boolean retval;
		String varValue = (String) node.jjtGetChild(0).jjtAccept(this, data);
		ASTQueryValue value = (ASTQueryValue) node.value;
		String expr = value.getExpression().substring(1, value.getExpression().length()-1); // remove quotation marks
		switch (value.getType()) {
			case AQLParserConstants.OP_EQUALS:
				retval = varValue.equals(expr.toUpperCase());
				break;
			case AQLParserConstants.OP_NOTEQUALS:
				retval = !varValue.equals(expr.toUpperCase());
				break;
			case AQLParserConstants.OP_MATCHES:
				RegexpSequenceSearcher rss = new RegexpSequenceSearcher(new Sequence[]{data});
				rss.setMatchingSubstring(true);
				rss.setSearchString(expr);
				retval = (rss.search().length==1);
				this.sequenceHits.addAll(rss.getSequenceHits().get(0));
				break;
			default:
				retval = false;
		}
		return retval;
	}

	@Override
	public Object visit(ASTVariable node, Sequence data) {
		String retval;
		ASTVariableValue value = (ASTVariableValue) node.value;
		if (value.isName()){
			retval = data.getName();
		} else {
			retval = data.getAlignedSequence();
		}
		
		if (value.getFromIndex()>0){
			int from;
			int to;
			from=value.getFromIndex()+1;
			if (value.getToIndex()>0){
				to=value.getToIndex()+1;
			} else {
				to=from;
			}
			retval = retval.substring(from, to);
		}
		return retval.toUpperCase();
	}

	/**
	 * @return the sequenceHits
	 */
	public List<Range<Integer>> getSequenceHits() {
		return sequenceHits;
	}
	
}
