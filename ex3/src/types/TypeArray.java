package types;

public class TypeArray extends Type
{
	public Type elementType;
	public boolean isNewArray;

	/* Named array typedef: array Name = elementType[]; */
	public TypeArray(String name, Type elementType)
	{
		this.name = name;
		this.elementType = elementType;
		this.isNewArray = false;
	}

	/* Anonymous array allocation: new elementType[size] */
	public TypeArray(Type elementType)
	{
		this.name = elementType.name + "[]";
		this.elementType = elementType;
		this.isNewArray = true;
	}

	@Override
	public boolean isArray()
	{
		return true;
	}
}