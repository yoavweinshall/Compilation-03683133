package ast;

import types.*;
import temp.*;
import ir.*;

public class AstExpBinop extends AstExp
{
	public int op;
	public AstExp left;
	public AstExp right;

	public AstExpBinop(AstExp left, AstExp right, int op)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== exp -> exp BINOP exp\n");
		this.left = left;
		this.right = right;
		this.op = op;
	}

	public void printMe()
	{
		String sop = "";
		if (op == 0) { sop = "+"; }
		if (op == 1) { sop = "-"; }
		if (op == 2) { sop = "*"; }
		if (op == 3) { sop = "/"; }
		if (op == 4) { sop = "<"; }
		if (op == 5) { sop = ">"; }
		if (op == 6) { sop = "="; }
		if (op == 7) { sop = "and"; }
		if (op == 8) { sop = "or"; }

		System.out.print("AST NODE BINOP EXP\n");

		if (left != null) left.printMe();
		if (right != null) right.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("BINOP(%s)", sop));

		if (left != null) AstGraphviz.getInstance().logEdge(serialNumber, left.serialNumber);
		if (right != null) AstGraphviz.getInstance().logEdge(serialNumber, right.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		Type t1 = left.semantMe();
		Type t2 = right.semantMe();

		/* Equality testing (=) */
		if (op == 6)
		{
			if (!Type.areComparable(t1, t2))
			{
				semanticError();
			}
			this.semantType = TypeInt.getInstance();
			return this.semantType;
		}

		/* Addition (+): int + int -> int, string + string -> string */
		if (op == 0)
		{
			if (t1 == TypeInt.getInstance() && t2 == TypeInt.getInstance())
			{
				this.semantType = TypeInt.getInstance();
				return this.semantType;
			}
			if (t1 == TypeString.getInstance() && t2 == TypeString.getInstance())
			{
				this.semantType = TypeString.getInstance();
				return this.semantType;
			}
			semanticError();
		}

		/* All other binary ops (-, *, /, <, >, and, or): int only */
		if (t1 != TypeInt.getInstance() || t2 != TypeInt.getInstance())
		{
			semanticError();
		}

		/* Division by constant zero */
		if (op == 3 && right instanceof AstExpInt && ((AstExpInt) right).value == 0)
		{
			semanticError();
		}

		this.semantType = TypeInt.getInstance();
		return this.semantType;
	}

	@Override
	public Temp irMe()
	{
		Temp t1 = left.irMe();
		Temp t2 = right.irMe();
		Temp dst = TempFactory.getInstance().getFreshTemp();

		switch (op)
		{
			case 0: Ir.getInstance().AddIrCommand(new IrCommandBinopAddIntegers(dst, t1, t2)); break;
			case 1: Ir.getInstance().AddIrCommand(new IrCommandBinopSubIntegers(dst, t1, t2)); break;
			case 2: Ir.getInstance().AddIrCommand(new IrCommandBinopMulIntegers(dst, t1, t2)); break;
			case 3: Ir.getInstance().AddIrCommand(new IrCommandBinopDivIntegers(dst, t1, t2)); break;
			case 4: Ir.getInstance().AddIrCommand(new IrCommandBinopLtIntegers(dst, t1, t2));  break;
			case 5: Ir.getInstance().AddIrCommand(new IrCommandBinopGtIntegers(dst, t1, t2));  break;
			case 6: Ir.getInstance().AddIrCommand(new IrCommandBinopEqIntegers(dst, t1, t2));  break;
			case 7: Ir.getInstance().AddIrCommand(new IrCommandBinopAndIntegers(dst, t1, t2)); break;
			case 8: Ir.getInstance().AddIrCommand(new IrCommandBinopOrIntegers(dst, t1, t2));  break;
		}
		return dst;
	}
}