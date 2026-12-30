package ir;

import java.util.Collections;
import java.util.List;
import temp.*;

public class IrCommandJumpIfEqToZero extends IrCommand
{
	public Temp t;
	public String labelName;

	public IrCommandJumpIfEqToZero(Temp t, String labelName)
	{
		this.t = t;
		this.labelName = labelName;
	}

	@Override
	public List<Temp> getUsedTemps()
	{
		return (t != null) ? Collections.singletonList(t) : Collections.emptyList();
	}

	@Override
	public String toString()
	{
		return "BEQZ " + t + ", " + labelName;
	}
}