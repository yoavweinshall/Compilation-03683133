package ir;

import java.util.Collections;
import java.util.List;
import temp.*;

public class IrCommandStore extends IrCommand
{
	public String varName;
	public String sourceName;
	public Temp src;

	public IrCommandStore(String varName, String sourceName, Temp src)
	{
		this.varName = varName;
		this.sourceName = sourceName;
		this.src = src;
	}

	@Override
	public List<Temp> getUsedTemps()
	{
		return (src != null) ? Collections.singletonList(src) : Collections.emptyList();
	}

	@Override
	public String toString()
	{
		return "STORE " + varName + " := " + src;
	}
}