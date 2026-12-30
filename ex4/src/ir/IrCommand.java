package ir;

import java.util.Collections;
import java.util.List;
import temp.*;

public abstract class IrCommand
{
	protected static int labelCounter = 0;

	public static String getFreshLabel(String msg)
	{
		return String.format("Label_%d_%s", labelCounter++, msg);
	}

	/* Temps read by this command (used by Ex4 propagation & Ex5 liveness) */
	public List<Temp> getUsedTemps()
	{
		return Collections.emptyList();
	}

	/* Temp written by this command, or null if none (used by Ex4 & Ex5) */
	public Temp getDefTemp()
	{
		return null;
	}
}