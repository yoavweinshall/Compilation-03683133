package ast;

import types.*;
import symboltable.*;
import temp.*;
import ir.*;

public class AstStmtReturn extends AstStmt
{
	public AstExp exp;

	public AstStmtReturn(AstExp exp)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		if (exp == null)
		{
			System.out.print("====================== stmt -> RETURN SEMICOLON\n");
		}
		else
		{
			System.out.print("====================== stmt -> RETURN exp SEMICOLON\n");
		}
		this.exp = exp;
	}

	public void printMe()
	{
		System.out.print("AST NODE RETURN STMT\n");

		if (exp != null) exp.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "RETURN");

		if (exp != null) AstGraphviz.getInstance().logEdge(serialNumber, exp.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		Type expectedRet = SymbolTable.getInstance().currentFunctionReturnType;
		if (expectedRet == null)
		{
			semanticError();
		}

		if (expectedRet == TypeVoid.getInstance())
		{
			if (exp != null)
			{
				semanticError();
			}
		}
		else
		{
			if (exp == null)
			{
				semanticError();
			}
			Type actualRet = exp.semantMe();
			if (!Type.isAssignable(expectedRet, actualRet))
			{
				semanticError();
			}
		}

		return null;
	}

	@Override
	public Temp irMe()
	{
		Temp val = (exp != null) ? exp.irMe() : null;
		Ir.getInstance().AddIrCommand(new IrCommandReturn(val));
		return null;
	}
}