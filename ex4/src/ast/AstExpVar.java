package ast;

import types.*;
import temp.*;

public class AstExpVar extends AstExp
{
	public AstVar var;

	public AstExpVar(AstVar var)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== exp -> var\n");
		this.var = var;
	}

	public void printMe()
	{
		System.out.print("AST NODE EXP VAR\n");

		if (var != null) var.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			"EXP\nVAR");

		AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		this.semantType = var.semantMe();
		return this.semantType;
	}

	@Override
	public Temp irMe()
	{
		return var.irMe();
	}
}