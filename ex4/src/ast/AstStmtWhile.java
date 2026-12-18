package ast;

import types.*;
import symboltable.*;
import temp.*;
import ir.*;

public class AstStmtWhile extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;

	public AstStmtWhile(AstExp cond, AstStmtList body)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== stmt -> WHILE ( exp ) { stmtList }\n");
		this.cond = cond;
		this.body = body;
	}

	public void printMe()
	{
		System.out.print("AST NODE WHILE STMT\n");

		if (cond != null) cond.printMe();
		if (body != null) body.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "WHILE");

		if (cond != null) AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
		if (body != null) AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		if (cond.semantMe() != TypeInt.getInstance())
		{
			semanticError();
		}

		SymbolTable st = SymbolTable.getInstance();
		st.beginScope();
		if (body != null) body.semantMe();
		st.endScope();

		return null;
	}

	@Override
	public Temp irMe()
	{
		String labelStart = IrCommand.getFreshLabel("while_start");
		String labelEnd = IrCommand.getFreshLabel("while_end");

		Ir.getInstance().AddIrCommand(new IrCommandLabel(labelStart));
		Temp condTemp = cond.irMe();
		Ir.getInstance().AddIrCommand(new IrCommandJumpIfEqToZero(condTemp, labelEnd));
		if (body != null) body.irMe();
		Ir.getInstance().AddIrCommand(new IrCommandJumpLabel(labelStart));
		Ir.getInstance().AddIrCommand(new IrCommandLabel(labelEnd));

		return null;
	}
}