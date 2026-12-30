package ir;
import temp.*;
public class IrCommandBinopOrIntegers extends IrCommandBinop
{
	public IrCommandBinopOrIntegers(Temp dst, Temp t1, Temp t2) { super(dst, t1, t2); }
	@Override public String toString() { return dst + " := " + t1 + " || " + t2; }
}