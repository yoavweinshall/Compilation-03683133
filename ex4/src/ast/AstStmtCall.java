package ast;

import types.*;
import temp.*;

public class AstStmtCall extends AstStmt
{
	public AstExpCall call;

	public AstStmtCall(AstExpCall call)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== stmt -> callExp SEMICOLON\n");
		this.call = call;
	}

	public void printMe()
	{
		System.out.print("AST NODE CALL STMT\n");

		if (call != null) call.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "CALL\nSTMT");

		if (call != null) AstGraphviz.getInstance().logEdge(serialNumber, call.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		if (call != null)
		{
			call.semantMe();
		}
		return null;
	}

	@Override
	public Temp irMe()
	{
		if (call != null) call.irMe();
		return null;
	}
}