package ir;
import temp.*;
public class IrCommandBinopDivIntegers extends IrCommandBinop
{
	public IrCommandBinopDivIntegers(Temp dst, Temp t1, Temp t2) { super(dst, t1, t2); }
	@Override public String toString() { return dst + " := " + t1 + " / " + t2; }
}