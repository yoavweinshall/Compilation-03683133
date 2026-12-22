package ast;

import types.*;
import symboltable.*;
import temp.*;

public class AstProgram extends AstNode
{
	public AstDecList decList;

	public AstProgram(AstDecList decList)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.print("====================== program -> decList\n");
		this.decList = decList;
	}

	public void printMe()
	{
		System.out.print("AST NODE PROGRAM\n");

		if (decList != null) decList.printMe();

		AstGraphviz.getInstance().logNode(serialNumber, "PROGRAM");

		if (decList != null) AstGraphviz.getInstance().logEdge(serialNumber, decList.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		/* Ensure global symbol table is initialized */
		SymbolTable st = SymbolTable.getInstance();
		st.globalInitializerActive = false;
		st.initializedGlobalNames.clear();

		/* Predeclare globals so main and declarations after main can resolve them.
		   Initializers are semantically checked later in source/declaration order. */
		for (AstDecList it = decList; it != null; it = it.tail)
		{
			if (it.head instanceof AstDecVar)
			{
				AstDecVar global = (AstDecVar) it.head;
				Type varType = global.type.semantMe();
				if (varType == null || varType == TypeVoid.getInstance())
				{
					global.semanticError();
				}
				if (st.findInCurrentScope(global.name) != null)
				{
					global.semanticError();
				}

				global.varKind = VarKind.GLOBAL;
				global.varIndex = 0;
				global.semantType = varType;
				global.predeclared = true;
				st.enter(global.name, varType, VarKind.GLOBAL, 0);
			}
		}

		if (decList != null)
		{
			decList.semantMe();
		}
		return null;
	}

	@Override
	public Temp irMe()
	{
		/* Pass 1: all global variables in source order (even if declared after main) */
		for (AstDecList it = decList; it != null; it = it.tail)
		{
			if (it.head instanceof AstDecVar)
			{
				it.head.irMe();
			}
		}

		/* Pass 2: function declarations (main) */
		for (AstDecList it = decList; it != null; it = it.tail)
		{
			if (it.head instanceof AstDecFunc)
			{
				it.head.irMe();
			}
		}

		return null;
	}
}