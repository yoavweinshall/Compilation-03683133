package ast;

import types.*;

public class AstVarSubscript extends AstVar
{
	public AstVar var;
	public AstExp subscript;

	public AstVarSubscript(AstVar var, AstExp subscript)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== var -> var [ exp ]\n");
		this.var = var;
		this.subscript = subscript;
	}

	public void printMe()
	{
		System.out.print("AST NODE SUBSCRIPT VAR\n");

		if (var != null) var.printMe();
		if (subscript != null) subscript.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			"SUBSCRIPT\nVAR\n...[...]");

		if (var != null) AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
		if (subscript != null) AstGraphviz.getInstance().logEdge(serialNumber, subscript.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		Type baseType = var.semantMe();
		if (baseType == null || !baseType.isArray())
		{
			semanticError();
		}

		Type subType = subscript.semantMe();
		if (subType != TypeInt.getInstance())
		{
			semanticError();
		}

		if (subscript instanceof AstExpInt && ((AstExpInt) subscript).value < 0)
		{
			semanticError();
		}

		Type elemType = ((TypeArray) baseType).elementType;
		this.semantType = elemType;
		return elemType;
	}
}