package ir;
import temp.*;
public class IrCommandBinopMulIntegers extends IrCommandBinop
{
	public IrCommandBinopMulIntegers(Temp dst, Temp t1, Temp t2) { super(dst, t1, t2); }
	@Override public String toString() { return dst + " := " + t1 + " * " + t2; }
}