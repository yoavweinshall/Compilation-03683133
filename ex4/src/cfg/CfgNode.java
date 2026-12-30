package cfg;

import java.util.ArrayList;
import java.util.List;
import ir.*;

public class CfgNode
{
	public final int id;
	public final IrCommand command;
	public final List<CfgNode> preds = new ArrayList<>();
	public final List<CfgNode> succs = new ArrayList<>();

	public CfgNode(int id, IrCommand command)
	{
		this.id = id;
		this.command = command;
	}

	public void addEdgeTo(CfgNode target)
	{
		if (target != null && !succs.contains(target))
		{
			succs.add(target);
			target.preds.add(this);
		}
	}

	@Override
	public String toString()
	{
		return "[" + id + "] " + command;
	}
}