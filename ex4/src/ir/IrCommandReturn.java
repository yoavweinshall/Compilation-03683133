package ir;

import java.util.Collections;
import java.util.List;
import temp.*;

public class IrCommandReturn extends IrCommand
{
	public Temp returnVal;

	public IrCommandReturn(Temp returnVal)
	{
		this.returnVal = returnVal;
	}

	@Override
	public List<Temp> getUsedTemps()
	{
		return (returnVal != null) ? Collections.singletonList(returnVal) : Collections.emptyList();
	}

	@Override
	public String toString()
	{
		return (returnVal != null) ? ("RETURN " + returnVal) : "RETURN";
	}
}