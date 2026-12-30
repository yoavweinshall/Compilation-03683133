package ast;

import types.*;
import temp.*;
import ir.*;

public class AstStmtAssign extends AstStmt
{
	public AstVar var;
	public AstExp exp;

	public AstStmtAssign(AstVar var, AstExp exp)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== stmt -> var ASSIGN exp SEMICOLON\n");
		this.var = var;
		this.exp = exp;
	}

	public void printMe()
	{
		System.out.print("AST NODE ASSIGN STMT\n");

		if (var != null) var.printMe();
		if (exp != null) exp.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			"ASSIGN\nleft := right\n");

		AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
		AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		Type varType = var.semantMe();
		Type expType = exp.semantMe();

		if (!Type.isAssignable(varType, expType))
		{
			semanticError();
		}

		return null;
	}

	@Override
	public Temp irMe()
	{
		Temp src = exp.irMe();
		if (var instanceof AstVarSimple)
		{
			AstVarSimple sv = (AstVarSimple) var;
			String irName = makeIrVarName(sv.name, sv.varKind, sv.varIndex);
			Ir.getInstance().AddIrCommand(new IrCommandStore(irName, sv.name, src));
		}
		return null;
	}
}