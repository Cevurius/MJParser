package rs.ac.bg.etf.pp1;

import rs.etf.pp1.symboltable.concepts.*;

public class MyStruct extends Struct {
	public static final int Set = 8;
	public MyStruct(int kind) {
        super(kind);
    }

    public MyStruct(int kind, Struct elemType) {
        super(kind, elemType);
    }
}
