package ast;

import types.*;
import symboltable.*;

public class AstType extends AstNode
{
	public String typeName;

	public AstType(String typeName)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== type -> %s\n", typeName);
		this.typeName = typeName;
	}

	public void printMe()
	{
		System.out.format("AST NODE TYPE( %s )\n", typeName);

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("TYPE\n(%s)", typeName));
	}

	@Override
	public Type semantMe()
	{
		SymbolTableEntry entry = SymbolTable.getInstance().findEntry(typeName);
		if (entry == null
			|| entry.kind != VarKind.NONE
			|| entry.type instanceof TypeFunction
			|| entry.type instanceof TypeForScopeBoundaries)
		{
			semanticError();
		}
		this.semantType = entry.type;
		return entry.type;
	}
}