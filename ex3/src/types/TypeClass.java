package types;

public class TypeClass extends Type
{
	public TypeClass father;
	public TypeList dataMembers;
	public int fieldCount;

	public TypeClass(TypeClass father, String name, TypeList dataMembers)
	{
		this.name = name;
		this.father = father;
		this.dataMembers = dataMembers;
		this.fieldCount = (father != null) ? father.fieldCount : 0;
	}

	@Override
	public boolean isClass()
	{
		return true;
	}

	/* True if this class is the same as `other` or inherits from `other` */
	public boolean isSubClassOf(TypeClass other)
	{
		for (TypeClass curr = this; curr != null; curr = curr.father)
		{
			if (curr == other)
			{
				return true;
			}
		}
		return false;
	}

	/* Adds a field (TypeClassVarDec) or method (TypeFunction) to this class */
	public void addMember(Type member)
	{
		this.dataMembers = new TypeList(member, this.dataMembers);
	}

	/* Search only in this class (not superclasses) */
	public Type findMemberInSelf(String memberName)
	{
		for (TypeList it = dataMembers; it != null; it = it.tail)
		{
			if (it.head != null && memberName.equals(it.head.name))
			{
				return it.head;
			}
		}
		return null;
	}

	/* Search in this class and then up the superclass chain */
	public Type findMember(String memberName)
	{
		for (TypeClass curr = this; curr != null; curr = curr.father)
		{
			Type found = curr.findMemberInSelf(memberName);
			if (found != null)
			{
				return found;
			}
		}
		return null;
	}
}