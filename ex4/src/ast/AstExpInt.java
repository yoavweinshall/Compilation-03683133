package ast;

import types.*;
import temp.*;
import ir.*;

public class AstExpInt extends AstExp
{
	public int value;

	public AstExpInt(int value)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== exp -> INT( %d )\n", value);
		this.value = value;
	}

	public void printMe()
	{
		System.out.format("AST NODE INT( %d )\n", value);

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("INT(%d)", value));
	}

	@Override
	public Type semantMe()
	{
		this.semantType = TypeInt.getInstance();
		return this.semantType;
	}
	
	@Override
	public Temp irMe()
	{
		Temp t = TempFactory.getInstance().getFreshTemp();
		Ir.getInstance().AddIrCommand(new IRcommandConstInt(t, value));
		return t;
	}
}