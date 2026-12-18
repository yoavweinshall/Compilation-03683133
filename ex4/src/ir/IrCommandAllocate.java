package ir;

public class IrCommandAllocate extends IrCommand
{
	public String varName;
	public String sourceName;

	public IrCommandAllocate(String varName, String sourceName)
	{
		this.varName = varName;
		this.sourceName = sourceName;
	}

	@Override
	public String toString()
	{
		return "ALLOC " + varName;
	}
}