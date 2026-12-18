package types;

public class TypeClassVarDec extends Type
{
	public Type t;
	public int fieldIndex;

	public TypeClassVarDec(Type t, String name)
	{
		this(t, name, 0);
	}

	public TypeClassVarDec(Type t, String name, int fieldIndex)
	{
		this.t = t;
		this.name = name;
		this.fieldIndex = fieldIndex;
	}
}