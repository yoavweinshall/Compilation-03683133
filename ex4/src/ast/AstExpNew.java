package ast;

import types.*;

public class AstExpNew extends AstExp
{
	public AstType type;
	public AstExp sizeExp;

	public AstExpNew(AstType type, AstExp sizeExp)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		if (sizeExp == null)
		{
			System.out.print("====================== newExp -> NEW type\n");
		}
		else
		{
			System.out.print("====================== newExp -> NEW type [ exp ]\n");
		}
		this.type = type;
		this.sizeExp = sizeExp;
	}

	public void printMe()
	{
		System.out.print("AST NODE NEW EXP\n");

		if (type != null) type.printMe();
		if (sizeExp != null) sizeExp.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			sizeExp == null ? "NEW" : "NEW\nARRAY");

		if (type != null) AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
		if (sizeExp != null) AstGraphviz.getInstance().logEdge(serialNumber, sizeExp.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		Type t = type.semantMe();

		if (sizeExp == null)
		{
			/* new T: T must be a previously defined class */
			if (t == null || !t.isClass())
			{
				semanticError();
			}
			this.semantType = t;
			return t;
		}
		else
		{
			/* new T[e]: T must be non-void, e must be int (> 0 if constant) */
			if (t == null || t == TypeVoid.getInstance())
			{
				semanticError();
			}

			Type sizeType = sizeExp.semantMe();
			if (sizeType != TypeInt.getInstance())
			{
				semanticError();
			}

			if (sizeExp instanceof AstExpInt && ((AstExpInt) sizeExp).value <= 0)
			{
				semanticError();
			}

			TypeArray arr = new TypeArray(t);
			this.semantType = arr;
			return arr;
		}
	}
}