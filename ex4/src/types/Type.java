package types;

public abstract class Type
{
	public String name;

	public boolean isClass() { return false; }
	public boolean isArray() { return false; }
	public boolean isNil()   { return false; }

	/*
	 * Checks whether a value of type `source` can be assigned/passed/returned
	 * to a destination of type `target` (Sections 2.2 - 2.5).
	 */
	public static boolean isAssignable(Type target, Type source)
	{
		if (target == null || source == null) return false;
		if (target == TypeVoid.getInstance() || source == TypeVoid.getInstance()) return false;

		/* Exact same type (primitives, same class, same named array) */
		if (target == source) return true;

		/* nil can be assigned to any class or array */
		if (source.isNil())
		{
			return target.isClass() || target.isArray();
		}

		/* Anonymous array allocation: new T[e] assigned to array defined over exact type T */
		if (source.isArray() && target.isArray())
		{
			TypeArray srcArr = (TypeArray) source;
			TypeArray tgtArr = (TypeArray) target;
			if (srcArr.isNewArray)
			{
				return tgtArr.elementType == srcArr.elementType;
			}
			return false;
		}

		/* Class inheritance: Son can be assigned to Father */
		if (target.isClass() && source.isClass())
		{
			return ((TypeClass) source).isSubClassOf((TypeClass) target);
		}

		return false;
	}

	/*
	 * Checks whether `t1 = t2` is semantically valid (Section 2.6).
	 */
	public static boolean areComparable(Type t1, Type t2)
	{
		if (t1 == null || t2 == null) return false;
		if (t1 == TypeVoid.getInstance() || t2 == TypeVoid.getInstance()) return false;

		if (t1 == t2) return true;

		if (t1.isNil())
		{
			return t2.isClass() || t2.isArray() || t2.isNil();
		}
		if (t2.isNil())
		{
			return t1.isClass() || t1.isArray();
		}

		if (t1.isClass() && t2.isClass())
		{
			TypeClass c1 = (TypeClass) t1;
			TypeClass c2 = (TypeClass) t2;
			return c1.isSubClassOf(c2) || c2.isSubClassOf(c1);
		}

		return false;
	}
}