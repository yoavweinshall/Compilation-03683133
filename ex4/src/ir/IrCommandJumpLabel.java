package ir;

public class IrCommandJumpLabel extends IrCommand
{
	public String labelName;

	public IrCommandJumpLabel(String labelName)
	{
		this.labelName = labelName;
	}

	@Override
	public String toString()
	{
		return "GOTO " + labelName;
	}
}