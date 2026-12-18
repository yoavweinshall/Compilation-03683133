package ir;

import java.util.Arrays;
import java.util.List;
import temp.*;

public abstract class IrCommandBinop extends IrCommand
{
	public Temp dst;
	public Temp t1;
	public Temp t2;

	protected IrCommandBinop(Temp dst, Temp t1, Temp t2)
	{
		this.dst = dst;
		this.t1 = t1;
		this.t2 = t2;
	}

	@Override
	public List<Temp> getUsedTemps()
	{
		return Arrays.asList(t1, t2);
	}

	@Override
	public Temp getDefTemp()
	{
		return dst;
	}
}