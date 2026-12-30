package ir;

import temp.*;

public class IrCommandLoad extends IrCommand
{
	public Temp dst;
	public String varName;
	public String sourceName;

	public IrCommandLoad(Temp dst, String varName, String sourceName)
	{
		this.dst = dst;
		this.varName = varName;
		this.sourceName = sourceName;
	}

	@Override
	public Temp getDefTemp()
	{
		return dst;
	}

	@Override
	public String toString()
	{
		return dst + " := LOAD " + varName;
	}
}