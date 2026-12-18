package dfa;

import java.util.*;
import cfg.*;

public class WorklistSolver<T>
{
	private final Map<CfgNode, T> inStates = new HashMap<>();
	private final Map<CfgNode, T> outStates = new HashMap<>();

	public void solve(Cfg cfg, DataFlowAnalysis<T> analysis)
	{
		inStates.clear();
		outStates.clear();

		List<CfgNode> nodes = cfg.getNodes();
		if (nodes.isEmpty()) return;

		/* Initialize all nodes to bottom */
		for (CfgNode n : nodes)
		{
			inStates.put(n, analysis.bottom());
			outStates.put(n, analysis.bottom());
		}

		if (analysis.getDirection() == DataFlowAnalysis.Direction.FORWARD)
		{
			solveForward(cfg, analysis);
		}
		else
		{
			solveBackward(cfg, analysis);
		}
	}

	private void solveForward(Cfg cfg, DataFlowAnalysis<T> analysis)
	{
		Deque<CfgNode> worklist = new ArrayDeque<>();
		Set<CfgNode> inWorklist = new HashSet<>();

		for (CfgNode n : cfg.getReachableNodes())
		{
			worklist.add(n);
			inWorklist.add(n);
		}

		CfgNode entry = cfg.getEntry();

		while (!worklist.isEmpty())
		{
			CfgNode n = worklist.poll();
			inWorklist.remove(n);

			T inVal;
			if (n == entry)
			{
				inVal = analysis.boundaryState();
				for (CfgNode p : n.preds)
				{
					inVal = analysis.join(inVal, outStates.get(p));
				}
			}
			else
			{
				inVal = analysis.bottom();
				for (CfgNode p : n.preds)
				{
					inVal = analysis.join(inVal, outStates.get(p));
				}
			}

			inStates.put(n, inVal);
			T newOut = analysis.transfer(n, inVal);

			if (!Objects.equals(newOut, outStates.get(n)))
			{
				outStates.put(n, newOut);
				for (CfgNode s : n.succs)
				{
					if (inWorklist.add(s))
					{
						worklist.add(s);
					}
				}
			}
		}
	}

	private void solveBackward(Cfg cfg, DataFlowAnalysis<T> analysis)
	{
		Deque<CfgNode> worklist = new ArrayDeque<>();
		Set<CfgNode> inWorklist = new HashSet<>();

		List<CfgNode> nodes = cfg.getNodes();
		for (int i = nodes.size() - 1; i >= 0; i--)
		{
			CfgNode n = nodes.get(i);
			worklist.add(n);
			inWorklist.add(n);
		}

		while (!worklist.isEmpty())
		{
			CfgNode n = worklist.poll();
			inWorklist.remove(n);

			T outVal = n.succs.isEmpty() ? analysis.boundaryState() : analysis.bottom();
			for (CfgNode s : n.succs)
			{
				outVal = analysis.join(outVal, inStates.get(s));
			}

			outStates.put(n, outVal);
			T newIn = analysis.transfer(n, outVal);

			if (!Objects.equals(newIn, inStates.get(n)))
			{
				inStates.put(n, newIn);
				for (CfgNode p : n.preds)
				{
					if (inWorklist.add(p))
					{
						worklist.add(p);
					}
				}
			}
		}
	}

	public T getInState(CfgNode node)
	{
		return inStates.get(node);
	}

	public T getOutState(CfgNode node)
	{
		return outStates.get(node);
	}
}