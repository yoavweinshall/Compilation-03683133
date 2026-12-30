package ir;

public class IrCommandLabel extends IrCommand
{
	public String labelName;

	public IrCommandLabel(String labelName)
	{
		this.labelName = labelName;
	}

	@Override
	public String toString()
	{
		return labelName + ":";
	}
}