package ast;

import types.*;

public abstract class AstNode
{
	/* Unique serial number for Graphviz DOT visualization */
	public int serialNumber;

	/* Line number in source code for semantic error reporting */
	public int lineNumber;

	/* Resolved semantic type annotation */
	public Type semantType;

	public void printMe()
	{
		System.out.print("AST NODE UNKNOWN\n");
	}

	public Type semantMe()
	{
		return null;
	}

	protected void semanticError()
	{
		throw new RuntimeException(String.valueOf(lineNumber));
	}
}