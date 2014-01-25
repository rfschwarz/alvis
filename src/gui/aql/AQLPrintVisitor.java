/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

package gui.aql;

/**
 *
 * @author rfs
 */
public class AQLPrintVisitor implements AQLParserVisitor {

	@Override
	public Object visit(SimpleNode node, Object data) {
		throw new RuntimeException("Visit SimpleNode");
	}

	@Override
	public Object visit(ASTStart node, Object data) {
		node.jjtGetChild(0).jjtAccept(this, data);
		System.out.println(";");
		return(data);
	}

	@Override
	public Object visit(ASTTerm node, Object data) {
		throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
	}

	@Override
	public Object visit(ASTPrime node, Object data) {
		node.jjtGetChild(0).jjtAccept(this, data);
		System.out.print(" && ");
		node.jjtGetChild(1).jjtAccept(this, data);
		return data;
	}

	@Override
	public Object visit(ASTOpNot node, Object data) {
		throw new UnsupportedOperationException("Not supported yet."); //To change body of generated methods, choose Tools | Templates.
	}

	@Override
	public Object visit(ASTQuery node, Object data) {
		node.jjtGetChild(0).jjtAccept(this, data);
		ASTQueryValue value = (ASTQueryValue) node.value;
		boolean wasRegexp=false;
		switch (value.getType()) {
			case AQLParserConstants.OP_EQUALS:
				System.out.print(" == ");
				break;
			case AQLParserConstants.OP_NOTEQUALS:
				System.out.print(" != ");
				break;
			case AQLParserConstants.OP_MATCHES:
				System.out.print(".matches(");
				wasRegexp=true;
				break;
		}
		System.out.print(value.getExpression());
		if (wasRegexp) System.out.print(")");
		return data;
	}

	@Override
	public Object visit(ASTVariable node, Object data) {
		ASTVariableValue value = (ASTVariableValue) node.value;
		if (value.isName()) {
			System.out.print("s.getName()");
		} else {
			System.out.print("s.getAlignedSequence()");
		}
		if (value.getFromIndex()>0) {
			System.out.print(".substring(" + value.getFromIndex());
		} 
		if (value.getToIndex()>0) {
			System.out.print("," + value.getToIndex() + ")");
		}
		return data;
	}
	
}
