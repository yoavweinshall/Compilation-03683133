package ir;
import temp.*;
public class IrCommandBinopAndIntegers extends IrCommandBinop
{
	public IrCommandBinopAndIntegers(Temp dst, Temp t1, Temp t2) { super(dst, t1, t2); }
	@Override public String toString() { return dst + " := " + t1 + " && " + t2; }
}