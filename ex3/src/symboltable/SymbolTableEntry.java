package symboltable;

import types.*;

public class SymbolTableEntry
{
	int index;
	public String name;
	public Type type;
	public SymbolTableEntry prevtop;
	public SymbolTableEntry next;
	public int prevtopIndex;

	/* AST annotation metadata (Tutorial 6) */
	public VarKind kind;
	public int varIndex;

	public SymbolTableEntry(
		String name,
		Type type,
		int index,
		SymbolTableEntry next,
		SymbolTableEntry prevtop,
		int prevtopIndex,
		VarKind kind,
		int varIndex)
	{
		this.index = index;
		this.name = name;
		this.type = type;
		this.next = next;
		this.prevtop = prevtop;
		this.prevtopIndex = prevtopIndex;
		this.kind = kind;
		this.varIndex = varIndex;
	}
}