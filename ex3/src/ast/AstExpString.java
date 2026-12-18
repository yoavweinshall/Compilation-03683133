package ast;

import types.*;

public class AstExpString extends AstExp
{
	public String value;

	public AstExpString(String value)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== exp -> STRING( %s )\n", value);
		this.value = value;
	}

	public void printMe()
	{
		System.out.format("AST NODE STRING( %s )\n", value);

		String clean = value.replace("\"", "");
		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("STRING(%s)", clean));
	}

	@Override
	public Type semantMe()
	{
		this.semantType = TypeString.getInstance();
		return this.semantType;
	}
}