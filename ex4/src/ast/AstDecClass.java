package ast;

import types.*;
import symboltable.*;

public class AstDecClass extends AstDec
{
	public String name;
	public String parentName;
	public AstDecList fields;

	public AstDecClass(String name, String parentName, AstDecList fields)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== classDec -> CLASS ID( %s )\n", name);
		this.name = name;
		this.parentName = parentName;
		this.fields = fields;
	}

	public void printMe()
	{
		System.out.format("AST NODE CLASS DEC( %s )\n", name);

		if (fields != null) fields.printMe();

		String label = (parentName == null)
			? String.format("CLASS\n(%s)", name)
			: String.format("CLASS\n(%s extends %s)", name, parentName);

		AstGraphviz.getInstance().logNode(serialNumber, label);

		if (fields != null) AstGraphviz.getInstance().logEdge(serialNumber, fields.serialNumber);
	}

	/* Push inherited members from oldest ancestor down to immediate father */
	private void enterInheritedMembers(SymbolTable st, TypeClass cls)
	{
		if (cls == null) return;
		enterInheritedMembers(st, cls.father);

		for (TypeList it = cls.dataMembers; it != null; it = it.tail)
		{
			Type member = it.head;
			if (member instanceof TypeClassVarDec)
			{
				TypeClassVarDec f = (TypeClassVarDec) member;
				st.enter(f.name, f.t, VarKind.FIELD, f.fieldIndex);
			}
			else if (member instanceof TypeFunction)
			{
				st.enter(member.name, member, VarKind.NONE, 0);
			}
		}
	}

	@Override
	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		/* [1] Class must be in global scope with a unique name */
		if (!st.isGlobalScope() || st.findInCurrentScope(name) != null)
		{
			semanticError();
		}

		/* [2] Resolve superclass if extends is specified */
		TypeClass father = null;
		if (parentName != null)
		{
			SymbolTableEntry parentEntry = st.findEntry(parentName);
			if (parentEntry == null
				|| parentEntry.kind != VarKind.NONE
				|| !parentEntry.type.isClass())
			{
				semanticError();
			}
			father = (TypeClass) parentEntry.type;
		}

		/* [3] Register class in global scope BEFORE body (allows self-referencing fields) */
		TypeClass tc = new TypeClass(father, name, null);
		st.enter(name, tc, VarKind.NONE, 0);

		/* [4] Begin class scope, load inherited members, and semant class body */
		st.currentClass = tc;
		st.beginScope();
		enterInheritedMembers(st, father);

		if (fields != null)
		{
			fields.semantMe();
		}

		st.endScope();
		st.currentClass = null;

		this.semantType = tc;
		return tc;
	}
}