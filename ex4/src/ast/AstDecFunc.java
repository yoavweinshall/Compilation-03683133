package ast;

import types.*;
import symboltable.*;
import temp.*;
import ir.*;

public class AstDecFunc extends AstDec
{
	public AstType returnType;
	public String name;
	public AstParamList params;
	public AstStmtList body;

	/* AST annotation metadata (Tutorial 6) */
	public int localVarCount = 0;

	public AstDecFunc(AstType returnType, String name, AstParamList params, AstStmtList body)
	{
		serialNumber = AstNodeSerialNumber.getFresh();
		System.out.format("====================== funcDec -> type ID( %s )\n", name);
		this.returnType = returnType;
		this.name = name;
		this.params = params;
		this.body = body;
	}

	public void printMe()
	{
		System.out.format("AST NODE FUNC DEC( %s )\n", name);

		if (returnType != null) returnType.printMe();
		if (params != null) params.printMe();
		if (body != null) body.printMe();

		AstGraphviz.getInstance().logNode(
			serialNumber,
			String.format("FUNC DEC\n(%s)", name));

		if (returnType != null) AstGraphviz.getInstance().logEdge(serialNumber, returnType.serialNumber);
		if (params != null) AstGraphviz.getInstance().logEdge(serialNumber, params.serialNumber);
		if (body != null) AstGraphviz.getInstance().logEdge(serialNumber, body.serialNumber);
	}

	private boolean sameSignature(TypeFunction f1, TypeFunction f2)
	{
		if (f1.returnType != f2.returnType) return false;
		TypeList p1 = f1.params;
		TypeList p2 = f2.params;
		while (p1 != null && p2 != null)
		{
			if (p1.head != p2.head) return false;
			p1 = p1.tail;
			p2 = p2.tail;
		}
		return p1 == null && p2 == null;
	}

	private TypeList buildParamTypeList(AstParamList node)
	{
		if (node == null) return null;

		Type t = node.type.semantMe();
		if (t == null || t == TypeVoid.getInstance())
		{
			node.semanticError();
		}
		node.semantType = t;
		return new TypeList(t, buildParamTypeList(node.tail));
	}

	@Override
	public Type semantMe()
	{
		SymbolTable st = SymbolTable.getInstance();

		/* [1] Resolve return type and parameter types (preserving order) */
		Type retType = returnType.semantMe();
		TypeList paramTypes = buildParamTypeList(params);
		TypeFunction funcType = new TypeFunction(retType, name, paramTypes);

		/* [2] Validate and register function in enclosing scope (before body, for recursion) */
		if (st.currentClass != null)
		{
			/* No overloading or shadowing within the same class */
			if (st.currentClass.findMemberInSelf(name) != null)
			{
				semanticError();
			}

			/* Check superclass chain for overriding or illegal shadowing */
			if (st.currentClass.father != null)
			{
				Type superMember = st.currentClass.father.findMember(name);
				if (superMember != null)
				{
					if (!(superMember instanceof TypeFunction))
					{
						semanticError();
					}
					if (!sameSignature(funcType, (TypeFunction) superMember))
					{
						semanticError();
					}
				}
			}

			st.currentClass.addMember(funcType);
			st.enter(name, funcType, VarKind.NONE, 0);
		}
		else
		{
			if (st.findInCurrentScope(name) != null)
			{
				semanticError();
			}
			st.enter(name, funcType, VarKind.NONE, 0);
		}

		/* [3] Begin function scope and enter parameters */
		st.currentFunctionReturnType = retType;
		st.resetFunctionCounters();
		st.beginScope();

		for (AstParamList it = params; it != null; it = it.tail)
		{
			if (st.findInCurrentScope(it.name) != null)
			{
				it.semanticError();
			}
			it.varKind = VarKind.PARAM;
			it.varIndex = st.nextParamIndex();
			st.enter(it.name, it.semantType, VarKind.PARAM, it.varIndex);
		}

		/* [4] Semant function body */
		if (body != null)
		{
			body.semantMe();
		}

		/* [5] Record local variable count annotation and close scope */
		this.localVarCount = st.localVarCounter;
		st.endScope();
		st.currentFunctionReturnType = null;

		this.semantType = funcType;
		return funcType;
	}

	@Override
	public Temp irMe()
	{
		Ir.getInstance().AddIrCommand(new IrCommandLabel(name));
		if (body != null)
		{
			body.irMe();
		}
		return null;
	}
}