package dfa;

import cfg.CfgNode;

public interface DataFlowAnalysis<T>
{
	enum Direction
	{
		FORWARD,
		BACKWARD
	}

	Direction getDirection();

	/* Bottom element of the lattice (initial state for chaotic iterations) */
	T bottom();

	/* Boundary state at CFG entry (FORWARD) or exit nodes (BACKWARD) */
	default T boundaryState()
	{
		return bottom();
	}

	/* Lattice join operator */
	T join(T a, T b);

	/* Transfer function for a single CFG node */
	T transfer(CfgNode node, T inputState);
}