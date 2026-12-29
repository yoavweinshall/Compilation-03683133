package dfa;

import java.util.*;
import cfg.*;
import ir.*;

public class UninitializedVarAnalysis implements DataFlowAnalysis<Set<String>>
{
	@Override
	public Direction getDirection()
	{
		return Direction.FORWARD;
	}

	@Override
	public Set<String> bottom()
	{
		return new HashSet<>();
	}

	@Override
	public Set<String> join(Set<String> a, Set<String> b)
	{
		Set<String> res = new HashSet<>(a);
		res.addAll(b);
		return res;
	}

	@Override
	public Set<String> transfer(CfgNode node, Set<String> in)
	{
		Set<String> out = new HashSet<>(in);
		IrCommand cmd = node.command;

		if (cmd instanceof IrCommandAllocate)
		{
			IrCommandAllocate alloc = (IrCommandAllocate) cmd;
			out.add(alloc.varName);
		}
		else if (cmd instanceof IRcommandConstInt)
		{
			IRcommandConstInt c = (IRcommandConstInt) cmd;
			out.remove(c.t.toString());
		}
		else if (cmd instanceof IrCommandLoad)
		{
			IrCommandLoad load = (IrCommandLoad) cmd;
			if (in.contains(load.varName))
			{
				out.add(load.dst.toString());
			}
			else
			{
				out.remove(load.dst.toString());
			}
		}
		else if (cmd instanceof IrCommandStore)
		{
			IrCommandStore store = (IrCommandStore) cmd;
			if (store.src != null && in.contains(store.src.toString()))
			{
				out.add(store.varName);
			}
			else
			{
				out.remove(store.varName);
			}
		}
		else if (cmd instanceof IrCommandBinop)
		{
			IrCommandBinop binop = (IrCommandBinop) cmd;
			boolean t1Uninit = binop.t1 != null && in.contains(binop.t1.toString());
			boolean t2Uninit = binop.t2 != null && in.contains(binop.t2.toString());
			if (t1Uninit || t2Uninit)
			{
				out.add(binop.dst.toString());
			}
			else
			{
				out.remove(binop.dst.toString());
			}
		}

		/* Each temp is read only once, so drop it after use to keep the sets small */
		for (temp.Temp used : cmd.getUsedTemps())
		{
			if (used != null) out.remove(used.toString());
		}

		return out;
	}

	/* Collects lexicographically sorted, deduplicated source names of uninitialized vars */
	public static Set<String> analyze(Cfg cfg)
	{
		UninitializedVarAnalysis analysis = new UninitializedVarAnalysis();
		WorklistSolver<Set<String>> solver = new WorklistSolver<>();
		solver.solve(cfg, analysis);

		Set<String> uninitVars = new TreeSet<>();
		for (CfgNode node : cfg.getReachableNodes())
		{
			if (node.command instanceof IrCommandLoad)
			{
				IrCommandLoad load = (IrCommandLoad) node.command;
				Set<String> inState = solver.getInState(node);
				if (inState != null && inState.contains(load.varName))
				{
					uninitVars.add(load.sourceName);
				}
			}
		}
		return uninitVars;
	}
}