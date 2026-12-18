package ir;

import java.util.Collections;
import java.util.List;
import temp.*;

public class IrCommandPrintInt extends IrCommand
{
	public Temp t;

	public IrCommandPrintInt(Temp t)
	{
		this.t = t;
	}

	@Override
	public List<Temp> getUsedTemps()
	{
		return (t != null) ? Collections.singletonList(t) : Collections.emptyList();
	}

	@Override
	public String toString()
	{
		return "PRINT_INT " + t;
	}
}