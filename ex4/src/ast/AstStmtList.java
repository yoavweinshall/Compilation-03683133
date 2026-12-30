package ast;

import types.*;
import temp.*;

public class AstStmtList extends AstNode
{
	public AstStmt head;
	public AstStmtList tail;

	public AstStmtList(AstStmt head, AstStmtList tail)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		if (tail != null) System.out.print("====================== stmts -> stmt stmts\n");
		if (tail == null) System.out.print("====================== stmts -> stmt      \n");
		this.head = head;
		this.tail = tail;
	}

	public void printMe()
	{
		System.out.print("AST NODE STMT LIST\n");

		if (head != null) head.printMe();
		if (tail != null) tail.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			"STMT\nLIST\n");

		if (head != null) AstGraphviz.getInstance().logEdge(serialNumber, head.serialNumber);
		if (tail != null) AstGraphviz.getInstance().logEdge(serialNumber, tail.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		if (head != null) head.semantMe();
		if (tail != null) tail.semantMe();
		return null;
	}

	@Override
	public Temp irMe()
	{
		if (head != null) head.irMe();
		if (tail != null) tail.irMe();
		return null;
	}
}