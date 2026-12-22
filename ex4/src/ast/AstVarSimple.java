package ast;

import types.*;
import symboltable.*;
import temp.*;
import ir.*;

public class AstVarSimple extends AstVar
{
	public String name;

	/* AST annotation metadata (Tutorial 6) */
	public VarKind varKind = VarKind.NONE;
	public int varIndex = 0;

	public AstVarSimple(String name)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== var -> ID( %s )\n", name);
		this.name = name;
	}

	public void printMe()
	{
		System.out.format("AST NODE SIMPLE VAR( %s )\n", name);

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("SIMPLE\nVAR\n(%s)", name));
	}

	@Override
	public Type semantMe()
	{
		SymbolTableEntry entry = SymbolTable.getInstance().findEntry(name);
		if (entry == null || entry.kind == VarKind.NONE)
		{
			semanticError();
		}

		if (SymbolTable.getInstance().globalInitializerActive &&
			SymbolTable.getInstance().isGlobalScope() &&
			entry.kind == VarKind.GLOBAL &&
			!SymbolTable.getInstance().initializedGlobalNames.contains(name))
		{
			semanticError();
		}

		this.varKind = entry.kind;
		this.varIndex = entry.varIndex;
		this.semantType = entry.type;
		return entry.type;
	}

	@Override
	public Temp irMe()
	{
		Temp dst = TempFactory.getInstance().getFreshTemp();
		String irName = makeIrVarName(name, varKind, varIndex);
		Ir.getInstance().AddIrCommand(new IrCommandLoad(dst, irName, name));
		return dst;
	}
}