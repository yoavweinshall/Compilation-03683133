package cfg;

import java.util.*;
import ir.*;

public class Cfg
{
	private final List<CfgNode> nodes = new ArrayList<>();
	private final CfgNode entry;

	public Cfg(List<IrCommand> commands)
	{
		Map<String, CfgNode> labelToNode = new HashMap<>();

		/* Pass 1: create a CFG node per IR command and index labels */
		for (int i = 0; i < commands.size(); i++)
		{
			IrCommand cmd = commands.get(i);
			CfgNode node = new CfgNode(i, cmd);
			nodes.add(node);

			if (cmd instanceof IrCommandLabel)
			{
				labelToNode.put(((IrCommandLabel) cmd).labelName, node);
			}
		}

		this.entry = nodes.isEmpty() ? null : nodes.get(0);

		/* Pass 2: connect control-flow edges */
		for (int i = 0; i < nodes.size(); i++)
		{
			CfgNode curr = nodes.get(i);
			IrCommand cmd = curr.command;
			CfgNode next = (i + 1 < nodes.size()) ? nodes.get(i + 1) : null;

			if (cmd instanceof IrCommandJumpLabel)
			{
				String target = ((IrCommandJumpLabel) cmd).labelName;
				curr.addEdgeTo(labelToNode.get(target));
			}
			else if (cmd instanceof IrCommandJumpIfEqToZero)
			{
				String target = ((IrCommandJumpIfEqToZero) cmd).labelName;
				curr.addEdgeTo(labelToNode.get(target));
				curr.addEdgeTo(next);
			}
			else if (cmd instanceof IrCommandReturn)
			{
				/* Return terminates the current control-flow path */
			}
			else
			{
				curr.addEdgeTo(next);
			}
		}
	}

	public List<CfgNode> getNodes()
	{
		return Collections.unmodifiableList(nodes);
	}

	public CfgNode getEntry()
	{
		return entry;
	}

	/* Returns nodes reachable from entry (ignores dead code after return/goto) */
	public Set<CfgNode> getReachableNodes()
	{
		Set<CfgNode> visited = new LinkedHashSet<>();
		if (entry == null) return visited;

		Deque<CfgNode> queue = new ArrayDeque<>();
		visited.add(entry);
		queue.add(entry);

		while (!queue.isEmpty())
		{
			CfgNode curr = queue.poll();
			for (CfgNode succ : curr.succs)
			{
				if (visited.add(succ))
				{
					queue.add(succ);
				}
			}
		}
		return visited;
	}
}