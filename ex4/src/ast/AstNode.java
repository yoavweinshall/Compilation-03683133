package ast;

import types.*;
import temp.*;
import symboltable.*;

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

	public Temp irMe()
	{
		return null;
	}

	protected void semanticError()
	{
		throw new RuntimeException(String.valueOf(lineNumber));
	}

	public static String makeIrVarName(String name, VarKind kind, int index)
	{
		if (kind == VarKind.GLOBAL)
		{
			return "global_" + name;
		}
		return kind.name().toLowerCase() + "_" + index + "_" + name;
	}
}