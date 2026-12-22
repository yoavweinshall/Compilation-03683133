package ast;

import types.*;
import symboltable.*;
import temp.*;
import ir.*;

public class AstDecVar extends AstDec
{
	public AstType type;
	public String name;
	public AstExp initExp;

	/* AST annotation metadata (Tutorial 6) */
	public VarKind varKind = VarKind.NONE;
	public int varIndex = 0;
	public boolean predeclared = false;

	public AstDecVar(AstType type, String name, AstExp initExp)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== varDec -> type ID( %s )\n", name);
		this.type = type;
		this.name = name;
		this.initExp = initExp;
	}

	public void printMe()
	{
		System.out.format("AST NODE VAR DEC( %s )\n", name);

		if (type != null) type.printMe();
		if (initExp != null) initExp.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("VAR DEC\n(%s)", name));

		if (type != null) AstGraphviz.getInstance().logEdge(serialNumber, type.serialNumber);
		if (initExp != null) AstGraphviz.getInstance().logEdge(serialNumber, initExp.serialNumber);
	}

	@Override
	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		if (predeclared)
		{
			Type varType = semantType;
			if (initExp != null)
			{
				st.globalInitializerActive = true;
				Type initType = initExp.semantMe();
				st.globalInitializerActive = false;
				if (!Type.isAssignable(varType, initType))
				{
					semanticError();
				}
			}
			st.initializedGlobalNames.add(name);
			return varType;
		}

		/* [1] Resolve declared type (cannot be void) */
		Type varType = type.semantMe();
		if (varType == null || varType == TypeVoid.getInstance())
		{
			semanticError();
		}

		/* [2] Check initializer expression if present */
		if (initExp != null)
		{
			Type initType = initExp.semantMe();
			if (!Type.isAssignable(varType, initType))
			{
				semanticError();
			}
		}

		/* [3] Distinguish class field vs global variable vs local variable */
		boolean isClassField = (st.currentClass != null && st.currentFunctionReturnType == null);

		if (isClassField)
		{
			/* No shadowing of fields or methods in self or any superclass */
			if (st.currentClass.findMember(name) != null)
			{
				semanticError();
			}

			int fieldIdx = ++st.currentClass.fieldCount;
			TypeClassVarDec fieldDec = new TypeClassVarDec(varType, name, fieldIdx);
			st.currentClass.addMember(fieldDec);

			this.varKind = VarKind.FIELD;
			this.varIndex = fieldIdx;
			st.enter(name, varType, VarKind.FIELD, fieldIdx);
		}
		else
		{
			/* Duplicate identifier in current scope */
			if (st.findInCurrentScope(name) != null)
			{
				semanticError();
			}

			if (st.isGlobalScope())
			{
				this.varKind = VarKind.GLOBAL;
				this.varIndex = 0;
			}
			else
			{
				this.varKind = VarKind.LOCAL;
				this.varIndex = st.nextLocalIndex();
			}
			st.enter(name, varType, this.varKind, this.varIndex);
		}

		this.semantType = varType;
		return varType;
	}

	@Override
	public Temp irMe()
	{
		String irName = makeIrVarName(name, varKind, varIndex);
		Ir.getInstance().AddIrCommand(new IrCommandAllocate(irName, name));

		if (initExp != null)
		{
			Temp val = initExp.irMe();
			Ir.getInstance().AddIrCommand(new IrCommandStore(irName, name, val));
		}
		return null;
	}
}