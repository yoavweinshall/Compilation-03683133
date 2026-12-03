package ast;

import types.*;
import symboltable.*;

public class AstDecArray extends AstDec
{
	public String name;
	public AstType elemType;

	public AstDecArray(String name, AstType elemType)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== arrayTypedef -> ARRAY ID( %s )\n", name);
		this.name = name;
		this.elemType = elemType;
	}

	public void printMe()
	{
		System.out.format("AST NODE ARRAY TYPEDEF( %s )\n", name);

		if (elemType != null) elemType.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("ARRAY\n(%s)", name));

		if (elemType != null) AstGraphviz.getInstance().logEdge(serialNumber, elemType.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		if (!st.isGlobalScope() || st.findInCurrentScope(name) != null)
		{
			semanticError();
		}

		Type t = elemType.semantMe();
		if (t == null || t == TypeVoid.getInstance())
		{
			semanticError();
		}

		TypeArray arrType = new TypeArray(name, t);
		st.enter(name, arrType, VarKind.NONE, 0);
		this.semantType = arrType;
		return arrType;
	}
}