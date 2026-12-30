package ast;

import types.*;

public class AstVarField extends AstVar
{
	public AstVar var;
	public String fieldName;

	/* AST annotation metadata (Tutorial 6) */
	public int fieldIndex = 0;

	public AstVarField(AstVar var, String fieldName)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== var -> var DOT ID( %s )\n", fieldName);
		this.var = var;
		this.fieldName = fieldName;
	}

	public void printMe()
	{
		System.out.print("AST NODE FIELD VAR\n");

		if (var != null) var.printMe();
		System.out.format("FIELD NAME( %s )\n", fieldName);

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("FIELD\nVAR\n...->%s", fieldName));

		if (var != null) AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		Type baseType = var.semantMe();
		if (baseType == null || !baseType.isClass())
		{
			semanticError();
		}

		TypeClass tc = (TypeClass) baseType;
		Type member = tc.findMember(fieldName);
		if (member == null || !(member instanceof TypeClassVarDec))
		{
			semanticError();
		}

		TypeClassVarDec field = (TypeClassVarDec) member;
		this.fieldIndex = field.fieldIndex;
		this.semantType = field.t;
		return field.t;
	}
}