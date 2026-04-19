package rs.ac.bg.etf.pp1;

import rs.etf.pp1.symboltable.*;
import rs.etf.pp1.symboltable.concepts.*;


public class MyTab extends Tab {
		
		MyStruct setType ;
		int temp;
	
	 public static void init() {
		 	Tab.init();
		 	
		 	
			Struct boolType = new Struct(Struct.Bool);
			Obj boolObj = Tab.insert(Obj.Type, "bool", boolType);
			boolObj.setAdr(-1);
			boolObj.setLevel(-1);
			
			MyStruct setType = new MyStruct(MyStruct.Set, Tab.intType);
			Obj setObj = Tab.insert(Obj.Type, "set", setType);
			setObj.setLevel(-1);
			setObj.setAdr(-1);
			
			Obj addMethod = Tab.insert(Obj.Meth, "add", Tab.noType);
	        addMethod.setLevel(-1);
	        Tab.openScope();
	        Tab.insert(Obj.Var, "a", setType);    // set u koji dodajemo
	        Tab.insert(Obj.Var, "b", Tab.intType); // element koji dodajemo
	        addMethod.setLocals(Tab.currentScope.getLocals());
	        Tab.closeScope();

	        // Metoda addAll(a:set, b:int[]) -> void
	        Obj addAllMethod = Tab.insert(Obj.Meth, "addAll", Tab.noType);
	        addAllMethod.setLevel(-1);
	        Tab.openScope();
	        Tab.insert(Obj.Var, "a", setType); // set u koji dodajemo
	        Tab.insert(Obj.Var, "b", new Struct(Struct.Array, Tab.intType)); // niz intova
	        addAllMethod.setLocals(Tab.currentScope.getLocals());
	        Tab.closeScope();
	        
	        Obj tempObj = Tab.insert(Obj.Var, "myTemp", Tab.intType);
	        tempObj.setLevel(0); 
	        tempObj.setAdr(0);
	 }
}
