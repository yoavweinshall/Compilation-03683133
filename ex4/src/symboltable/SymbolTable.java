package symboltable;

import java.io.File;
import java.io.PrintWriter;
import java.util.HashSet;
import java.util.Set;
import types.*;

public class SymbolTable
{
	private int hashArraySize = 101;
	private SymbolTableEntry[] table = new SymbolTableEntry[hashArraySize];
	private SymbolTableEntry top;
	private int topIndex = 0;

	/* Semantic context state */
	public Type currentFunctionReturnType = null;
	public TypeClass currentClass = null;
	public int scopeDepth = 0;
	public int localVarCounter = 0;
	public int paramCounter = 0;
	public boolean globalInitializerActive = false;
	public Set<String> initializedGlobalNames = new HashSet<>();

	private int hash(String s)
	{
		return (s.hashCode() & 0x7fffffff) % hashArraySize;
	}

	public void enter(String name, Type t)
	{
		enter(name, t, VarKind.NONE, 0);
	}

	public void enter(String name, Type t, VarKind kind, int varIndex)
	{
		int hashValue = hash(name);
		SymbolTableEntry next = table[hashValue];
		SymbolTableEntry e = new SymbolTableEntry(name, t, hashValue, next, top, topIndex++, kind, varIndex);
		top = e;
		table[hashValue] = e;
		// printMe();
	}

	/* Find innermost entry with `name` (returns full entry including VarKind & varIndex) */
	public SymbolTableEntry findEntry(String name)
	{
		for (SymbolTableEntry e = table[hash(name)]; e != null; e = e.next)
		{
			if (name.equals(e.name))
			{
				return e;
			}
		}
		return null;
	}

	/* Find innermost type with `name` */
	public Type find(String name)
	{
		SymbolTableEntry e = findEntry(name);
		return (e != null) ? e.type : null;
	}

	/* Find `name` ONLY in the current (innermost) scope */
	public Type findInCurrentScope(String name)
	{
		for (SymbolTableEntry e = top; e != null; e = e.prevtop)
		{
			if ("SCOPE-BOUNDARY".equals(e.name))
			{
				break;
			}
			if (name.equals(e.name))
			{
				return e.type;
			}
		}
		return null;
	}

	public boolean isGlobalScope()
	{
		return scopeDepth == 0;
	}

	public void resetFunctionCounters()
	{
		localVarCounter = 0;
		paramCounter = 0;
	}

	public int nextLocalIndex()
	{
		return ++localVarCounter;
	}

	public int nextParamIndex()
	{
		return ++paramCounter;
	}

	public void beginScope()
	{
		scopeDepth++;
		enter("SCOPE-BOUNDARY", new TypeForScopeBoundaries("NONE"), VarKind.NONE, 0);
	}

	public void endScope()
	{
		while (top != null && !"SCOPE-BOUNDARY".equals(top.name))
		{
			table[top.index] = top.next;
			topIndex--;
			top = top.prevtop;
		}
		if (top != null)
		{
			table[top.index] = top.next;
			topIndex--;
			top = top.prevtop;
		}
		scopeDepth--;
		// printMe();
	}

	public static int n = 0;

	public void printMe()
	{
		String dirname = "./output/";
		String filename = String.format("SYMBOL_TABLE_%d_IN_GRAPHVIZ_DOT_FORMAT.txt", n++);

		try
		{
			new File(dirname).mkdirs();
			PrintWriter fileWriter = new PrintWriter(dirname + filename);

			fileWriter.print("digraph structs {\n");
			fileWriter.print("rankdir = LR\n");
			fileWriter.print("node [shape=record];\n");

			fileWriter.print("hashTable [label=\"");
			for (int i = 0; i < hashArraySize - 1; i++)
			{
				fileWriter.format("<f%d>\n%d\n|", i, i);
			}
			fileWriter.format("<f%d>\n%d\n\"];\n", hashArraySize - 1, hashArraySize - 1);

			for (int i = 0; i < hashArraySize; i++)
			{
				if (table[i] != null)
				{
					fileWriter.format("hashTable:f%d -> node_%d_0:f0;\n", i, i);
				}
				int j = 0;
				for (SymbolTableEntry it = table[i]; it != null; it = it.next)
				{
					fileWriter.format("node_%d_%d ", i, j);
					fileWriter.format("[label=\"<f0>%s|<f1>%s|<f2>prevtop=%d|<f3>next\"];\n",
						it.name,
						(it.type != null && it.type.name != null) ? it.type.name : "null",
						it.prevtopIndex);

					if (it.next != null)
					{
						fileWriter.format("node_%d_%d -> node_%d_%d [style=invis,weight=10];\n", i, j, i, j + 1);
						fileWriter.format("node_%d_%d:f3 -> node_%d_%d:f0;\n", i, j, i, j + 1);
					}
					j++;
				}
			}
			fileWriter.print("}\n");
			fileWriter.close();
		}
		catch (Throwable ignored)
		{
			/* Do not fail semantic analysis if debug graphviz logging fails */
		}
	}

	private static SymbolTable instance = null;

	protected SymbolTable() {}

	public static SymbolTable getInstance()
	{
		if (instance == null)
		{
			instance = new SymbolTable();

			/* Primitive types */
			instance.enter("int", TypeInt.getInstance());
			instance.enter("string", TypeString.getInstance());
			instance.enter("void", TypeVoid.getInstance());

			/* Library functions */
			instance.enter(
				"PrintInt",
				new TypeFunction(
					TypeVoid.getInstance(),
					"PrintInt",
					new TypeList(TypeInt.getInstance(), null)));

			instance.enter(
				"PrintString",
				new TypeFunction(
					TypeVoid.getInstance(),
					"PrintString",
					new TypeList(TypeString.getInstance(), null)));
		}
		return instance;
	}
}