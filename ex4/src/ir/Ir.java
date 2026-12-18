package ir;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ir
{
	private final List<IrCommand> commands = new ArrayList<>();

	public void AddIrCommand(IrCommand cmd)
	{
		if (cmd != null)
		{
			commands.add(cmd);
		}
	}

	public List<IrCommand> getCommands()
	{
		return Collections.unmodifiableList(commands);
	}

	private static Ir instance = null;

	protected Ir() {}

	public static Ir getInstance()
	{
		if (instance == null)
		{
			instance = new Ir();
		}
		return instance;
	}
}