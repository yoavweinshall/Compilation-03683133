package ast;

import types.*;
import symboltable.*;
import temp.*;
import ir.*;

public class AstStmtIf extends AstStmt
{
	public AstExp cond;
	public AstStmtList body;
	public AstStmtList elseBody;

	public AstStmtIf(AstExp cond, AstStmtList body, AstStmtList elseBody)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		if (elseBody == null)
		{
			System.out.print("====================== stmt -> IF ( exp ) { stmtList }\n");
		}
		else
		{
			System.out.print("====================== stmt -> IF ( exp ) { stmtList } ELSE { stmtList }\n");
		}
		this.cond = cond;
		this.body = body;
		this.elseBody = elseBody;
	}

	public void printMe()
	{
		System.out.print("AST NODE IF STMT\n");

		if (cond != null) cond.printMe();
		if (body != null) body.printMe();
		if (elseBody != null) elseBody.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			elseBody == null ? "IF" : "IF\nELSE");

		if (cond != null) AstGraphviz.getInstance().logEdge(serialNumber, cond.serialNumber);
		if (body != null) AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
		if (elseBody != null) AstGraphviz.getInstance().logEdge(serialNumber, elseBody.serialNumber);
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

		if (elseBody != null)
		{
			st.beginScope();
			elseBody.semantMe();
			st.endScope();
		}

		return null;
	}

	@Override
	public Temp irMe()
	{
		if (elseBody == null)
		{
			String labelEnd = IrCommand.getFreshLabel("if_end");
			Temp condTemp = cond.irMe();
			Ir.getInstance().AddIrCommand(new IrCommandJumpIfEqToZero(condTemp, labelEnd));
			if (body != null) body.irMe();
			Ir.getInstance().AddIrCommand(new IrCommandLabel(labelEnd));
		}
		else
		{
			String labelElse = IrCommand.getFreshLabel("if_else");
			String labelEnd = IrCommand.getFreshLabel("if_end");
			Temp condTemp = cond.irMe();
			Ir.getInstance().AddIrCommand(new IrCommandJumpIfEqToZero(condTemp, labelElse));
			if (body != null) body.irMe();
			Ir.getInstance().AddIrCommand(new IrCommandJumpLabel(labelEnd));
			Ir.getInstance().AddIrCommand(new IrCommandLabel(labelElse));
			elseBody.irMe();
			Ir.getInstance().AddIrCommand(new IrCommandLabel(labelEnd));
		}
		return null;
	}
}