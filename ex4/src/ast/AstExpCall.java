package ast;

import types.*;
import symboltable.*;
import temp.*;
import ir.*;

public class AstExpCall extends AstExp
{
	public AstVar var;
	public String funcName;
	public AstExpList args;

	public AstExpCall(AstVar var, String funcName, AstExpList args)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== callExp -> ID( %s ) ( args )\n", funcName);
		this.var = var;
		this.funcName = funcName;
		this.args = args;
	}

	public void printMe()
	{
		System.out.format("AST NODE CALL EXP( %s )\n", funcName);

		if (var != null) var.printMe();
		if (args != null) args.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("CALL\n(%s)", funcName));

		if (var != null) AstGraphviz.getInstance().logEdge(serialNumber, var.serialNumber);
		if (args != null) AstGraphviz.getInstance().logEdge(serialNumber, args.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		TypeFunction funcType = null;

		if (var == null)
		{
			/* Direct function or in-class method call */
			SymbolTableEntry entry = SymbolTable.getInstance().findEntry(funcName);
			if (entry == null || !(entry.type instanceof TypeFunction))
			{
				semanticError();
			}
			funcType = (TypeFunction) entry.type;
		}
		else
		{
			/* Method call on an object: v.f(...) */
			Type baseType = var.semantMe();
			if (baseType == null || !baseType.isClass())
			{
				semanticError();
			}
			Type member = ((TypeClass) baseType).findMember(funcName);
			if (member == null || !(member instanceof TypeFunction))
			{
				semanticError();
			}
			funcType = (TypeFunction) member;
		}

		/* Validate argument count and types */
		AstExpList argIt = args;
		TypeList paramIt = funcType.params;

		while (argIt != null && paramIt != null)
		{
			Type argType = argIt.head.semantMe();
			if (!Type.isAssignable(paramIt.head, argType))
			{
				semanticError();
			}
			argIt = argIt.tail;
			paramIt = paramIt.tail;
		}

		if (argIt != null || paramIt != null)
		{
			semanticError();
		}

		this.semantType = funcType.returnType;
		return funcType.returnType;
	}

	@Override
	public Temp irMe()
	{
		if ("PrintInt".equals(funcName) && args != null && args.head != null)
		{
			Temp t = args.head.irMe();
			Ir.getInstance().AddIrCommand(new IrCommandPrintInt(t));
		}
		return null;
	}
}