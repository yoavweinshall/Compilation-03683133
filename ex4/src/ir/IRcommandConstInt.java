package ir;

import temp.*;

public class IRcommandConstInt extends IrCommand
{
	public Temp t;
	public int value;

	public IRcommandConstInt(Temp t, int value)
	{
		this.t = t;
		this.value = value;
	}

	@Override
	public Temp getDefTemp()
	{
		return t;
	}

	@Override
	public String toString()
	{
		return t + " := " + value;
	}
}