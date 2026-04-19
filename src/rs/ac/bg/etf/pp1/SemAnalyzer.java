package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Stack;

import org.apache.log4j.Logger;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class SemAnalyzer extends VisitorAdaptor {
	
	private boolean errorDetected = false, returnHappend;
	Logger log = Logger.getLogger(getClass());
	private Obj curProg, curMethod, mainMethod;
	private Struct curType  = Tab.noType, constantType;
	private Struct boolType = Tab.find("bool").getType();
	private Struct setType = Tab.find("set").getType();
	private Struct returnedType = Tab.noType;
	
	private int loopCnt = 0, constant;
	int nVars;
	
	List<Struct> finalActParList;
	Stack<List<Struct>> actParLists = new Stack<>();

	/* LOG MESSAGES */
	public void report_error(String message, SyntaxNode info) {
		errorDetected  = true;
		StringBuilder msg = new StringBuilder(message);
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.error(msg.toString());
	}

	public void report_info(String message, SyntaxNode info) {
		StringBuilder msg = new StringBuilder(message); 
		int line = (info == null) ? 0: info.getLine();
		if (line != 0)
			msg.append (" na liniji ").append(line);
		log.info(msg.toString());
	}
	
	public boolean passed() {
		return !errorDetected;
	}

	@Override
	public void visit(ProgName progName) {
		curProg = Tab.insert(Obj.Prog, progName.getI1(), Tab.noType);
		Tab.openScope();
	}
	
	@Override
	public void visit(Program prog) {
		//Tab.find(ime programa) je rizicno zato sto mozda postoji neka globalna promenljiva ili fja koja se zove isto
		//prevezemo simbole
		nVars = Tab.currentScope().getnVars();
		Tab.chainLocalSymbols(curProg);
		Tab.closeScope();
		curProg = null;
		if(mainMethod == null || mainMethod.getLevel() > 0) report_error("Main metoda ne postoji ili nije adekvatna!", prog);
	}
	
	@Override
	public void visit(ConDec constants) {
		Obj conObj = Tab.find(constants.getI1());
		if(conObj != Tab.noObj) {
			report_error("Dvostruka definicija konstante: " + constants.getI1(), constants);
		}
		else {
			// int x = 'a' ce moci bez ovog ifa
			if(constantType.assignableTo(curType)) {
				conObj = Tab.insert(Obj.Con, constants.getI1() , curType);
				conObj.setAdr(constant);
			}
			else {
				report_error("Neispravna dodela konstante: " + constants.getI1(), constants);
			}
		}
		
	}
	
	@Override
	public void visit(Constant_n c_n) {
		constant = c_n.getN1();
		constantType = Tab.intType;
	}
	
	@Override
	public void visit(Constant_c c_c) {
		constant = c_c.getC1();
		constantType = Tab.charType;
	}
	
	@Override
	public void visit(Constant_b c_b) {
		constant = c_b.getB1();
		constantType = boolType;
	}
	
	@Override
	public void visit(VarDec_v varDec_v) {
		Obj varObj = null;
		if(curMethod == null)
			varObj = Tab.find(varDec_v.getI1());
		else
			varObj = Tab.currentScope().findSymbol(varDec_v.getI1());
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, varDec_v.getI1(), curType);
		}else {
			report_error("Dvostruka definicija konstante: " + varDec_v.getI1(), varDec_v);
		}
	}
	
	@Override
	public void visit(VarDec_arr varDec_arr ) {
		Obj varObj = null;
		if(curMethod == null)
			varObj = Tab.find(varDec_arr.getI1());
		else
			varObj = Tab.currentScope().findSymbol(varDec_arr.getI1());
		if(varObj == null || varObj == Tab.noObj) {
			Tab.insert(Obj.Var, varDec_arr.getI1() , new Struct(Struct.Array, curType));
		}
		else {
			report_error("Dvostruka definicija konstante: " + varDec_arr.getI1(), varDec_arr);
		}
	}
	

	@Override
	public void visit(MethodType_t mt) {
		mt.obj = curMethod = Tab.insert(Obj.Meth, mt.getI2(), curType);
		
		Tab.openScope();
	}
	
	
	@Override
	public void visit(MethodType_v mt) {
		if(mt.getI1().equalsIgnoreCase("main")) {
			curType = Tab.noType;
			mt.obj = curMethod = Tab.insert(Obj.Meth, mt.getI1(), curType);
			mainMethod = curMethod;
		}
		else {
			curType = Tab.noType;
			mt.obj = curMethod = Tab.insert(Obj.Meth, mt.getI1(), curType);
		}
		
		
		Tab.openScope();
		
	}
	
	@Override
	public void visit(MethodDecl md) {
		Tab.chainLocalSymbols(curMethod);
		Tab.closeScope();
		
		if(curMethod.getType() == Tab.noType) {
			if(!returnHappend) {}//nema veze
			else {
				if(returnedType == Tab.noType) {
					
				}
				else {
					report_error("Vracena vrednost u void metodi! " + returnedType.getKind() + " " + returnedType, md);
				}
			}
		}
		else {
			if(!returnHappend)
				report_error("Ne postoji iskaz return unutar metode: " + curMethod.getName(), md);
			else {
				if(curMethod.getType().equals(returnedType)) {
					
				}
				else {
					report_error("Povratna vrednost ne odgovara tipu metode " + curMethod.getName() + 
							"\nMetoda: " + curMethod.getType().getKind() + "\nVraceno: "+returnedType.getKind(), md);
				}
			}
		}
		
		curMethod = null;
		returnHappend = false;
		
	}
	
	@Override
	public void visit(FormPars_p fp_p) {
		Obj varObj = null;
		if(curMethod == null)
			report_error("Semanticka greska: ", fp_p);
		else
			varObj = Tab.currentScope().findSymbol(fp_p.getI2());
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, fp_p.getI2(), curType);
			varObj.setFpPos(1);
			curMethod.setLevel(curMethod.getLevel() + 1);
		}else {
			report_error("Dvostruka definicija formalnog parametra: " + fp_p.getI2(), fp_p);
		}
	}
	
	@Override
	public void visit(FormPars_arr fp_arr ) {
		Obj varObj = null;
		if(curMethod == null)
			report_error("Semanticka greska: ", fp_arr);
		else
			varObj = Tab.currentScope().findSymbol(fp_arr.getI2());
		if(varObj == null || varObj == Tab.noObj) {
			varObj = Tab.insert(Obj.Var, fp_arr.getI2() , new Struct(Struct.Array, curType));
			varObj.setFpPos(1);
			curMethod.setLevel(curMethod.getLevel() + 1);
		}
		else {
			report_error("Dvostruka definicija formalnog parametra: " + fp_arr.getI2(), fp_arr);
		}
	}
	
	
	@Override
	public void visit(Type_ type) {
		Obj typeObj = Tab.find(type.getI1());
		if(typeObj == Tab.noObj) {
			report_error("Nepostojeci tip: " + type.getI1(), type);
			type.struct = curType = Tab.noType;
		}
		else if(typeObj.getKind() != Obj.Type) {
			//nasao je tip ali nije adekvatan (npr ime metode ili funkcije)
			report_error("Neodgovarajuci tip: " + type.getI1(), type);
			type.struct = curType = Tab.noType;
			
		}
		else {
			
			type.struct = curType = typeObj.getType();
		}
	}
	
	@Override
	public void visit(Type_set types) {
		Obj typeObj = MyTab.find("set");
		types.struct = curType = typeObj.getType();
	}
	
	@Override
	public void visit(FactorSub_n factorSub_n) {
		factorSub_n.struct = Tab.intType;
	}
	
	@Override
	public void visit(FactorSub_c factorSub_c) {
		factorSub_c.struct = Tab.charType;
	}
	
	@Override
	public void visit(FactorSub_b factorSub_b) {
		factorSub_b.struct = boolType;
	}
	
	@Override
	public void visit(FactorSub_var factorSub_var) {
		factorSub_var.struct = factorSub_var.getDesignator().obj.getType();
	}
	
	@Override
	public void visit(FactorSub_new_array fsna) {
		if(fsna.getExpr().struct.equals(Tab.intType)) {
			
			
			if (curType == MyTab.find("set").getType()) {
		        fsna.struct = MyTab.find("set").getType();
		    }
		    // Ako je tip obican
		    else {
		        fsna.struct = new Struct(Struct.Array, curType);
		    }
		}
		else {
			report_error("Velicina niza nije int tipa!", fsna);
			fsna.struct = Tab.noType;
		}
	}
	
	
	
	
	@Override
	public void visit(FactorSub_expr fse) {
		fse.struct = fse.getExpr().struct;
	}
	
	@Override
	public void visit(FactorSub_meth fsm) {
		if(fsm.getDesignator().obj.getKind() != Obj.Meth) {
			report_error("Poziv neodgovarajuce metode: " + fsm.getDesignator().obj.getName(), fsm);
			fsm.struct = Tab.noType;
		}
		else
			fsm.struct = fsm.getDesignator().obj.getType();
	}
	
	
	@Override
	public void visit(FactorSub_setop fss) {
		Obj left = fss.getDesignator().obj;
		Obj right = fss.getDesignator1().obj;
		
		if(!left.getType().equals(right.getType())) {
			report_error("Nisu oba operanda setovi", fss);
			fss.struct = Tab.noType;
		}
		else if(left.getType() != MyTab.find("set").getType()){
			report_error("Set operacija nije izvrsena nad setovima", fss);
			fss.struct = Tab.noType;
		}
		else {
			fss.struct = fss.getDesignator().obj.getType();
		}
	}
	
	@Override
	public void visit(FactorSub_map fsm) {
		Obj func = fsm.getDesignator().obj;
	    Obj array = fsm.getDesignator1().obj;

	    // Provera da je leva strana funkcija
	    if (func.getKind() != Obj.Meth) {
	        report_error("Leva strana map izraza mora biti funkcija", fsm);
	        fsm.struct = Tab.noType;
	        return;
	    }

	    // Provera da funkcija ima tacno jedan parametar tipa int i da vraca int
	    Collection<Obj> params = func.getLocalSymbols();

	    int paramCount = 0;
	    boolean paramOk = false;
	    for (Obj o : params) {
	        if (o.getKind() == Obj.Var) {
	            paramCount++;
	            if (o.getType().equals(Tab.intType)) {
	                paramOk = true;
	            }
	        }
	    }

	    if (paramCount != 1 || !paramOk || !func.getType().equals(Tab.intType)) {
	        report_error("Funkcija u 'map' izrazu mora imati jedan int parametar i da vraca int", fsm);
	        fsm.struct = Tab.noType;
	        return;
	    }

	    // Provera da je desna strana niz int-ova
	    Struct arrayType = array.getType();
	    if (arrayType.getKind() != Struct.Array || !arrayType.getElemType().equals(Tab.intType)) {
	        report_error("Desna strana 'map' izraza mora biti niz celobrojnih vrednosti", fsm);
	        fsm.struct = Tab.noType;
	        return;
	    }

	    // Ako su svi uslovi zadovoljeni, rezultat je int
	    fsm.struct = Tab.intType;
	}
	
	@Override
	public void visit(Factor f) {
		if(f.getUnary() instanceof Unary_m) {
			if(f.getFactorSub().struct.equals(Tab.intType))
				f.struct = Tab.intType;
			else {
				report_error("Negacija ne int vrednosti", f);
				f.struct = Tab.noType;
			}
		}
		else
			f.struct = f.getFactorSub().struct;
	}
	
	@Override
	public void visit(MulopFactorList_factor mf) {
		mf.struct = mf.getFactor().struct;
	}
	
	@Override
	public void visit(MulopFactorList_mul mm) {
		Struct left = mm.getMulopFactorList().struct;
		Struct right = mm.getFactor().struct;
		if(left.equals(Tab.intType) && right.equals(Tab.intType)) {
			mm.struct = Tab.intType;
		}
		else {
			report_error("Mulop operacija sa ne int vrednosti", mm);
			mm.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(Term term) {
		term.struct = term.getMulopFactorList().struct;
	}
	
	@Override
	public void visit(AddopTermList_term att) {
		att.struct = att.getTerm().struct;
	}
	
	@Override
	public void visit(AddopTermList_add ata) {
		Struct left = ata.getAddopTermList().struct;
		Struct right = ata.getTerm().struct;
		if(left.equals(Tab.intType) && right.equals(Tab.intType)) {
			ata.struct = Tab.intType;
		}
		else {
			report_error("Addop operacija sa ne int vrednosti", ata);
			ata.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(Expr expr) {
		expr.struct = expr.getAddopTermList().struct;
	}
	
	@Override
	public void visit(Designator_var dv) {
		Obj var = Tab.find(dv.getI1());
		if(var == Tab.noObj) {
			report_error("Pristup nedefinisanoj promenljivi "+ dv.getI1(), dv);
			dv.obj = Tab.noObj;
		}
		else if(var.getKind() != Obj.Var && var.getKind() != Obj.Con && var.getKind() != Obj.Meth) {
			report_error("Neodgovarajuca promenljiva "+ dv.getI1(), dv);
			dv.obj = Tab.noObj;
		}
		else {
			dv.obj = var;
		}
	}
	
	@Override
	public void visit(DesignatorArrayName dan) {
		Obj arrObj = Tab.find(dan.getI1());
		if(arrObj == Tab.noObj) {
			report_error("Pristup nedefinisanoj promenljivi niza "+ dan.getI1(), dan);
			dan.obj = Tab.noObj;
		}
		else if(arrObj.getKind() != Obj.Var || arrObj.getType().getKind() != Struct.Array ) {
			//druga provera je da li mu je tip slozen
			report_error("Neodgovarajuca promenljiva niza "+ dan.getI1() + "arrObj.getKind() : " + arrObj.getKind()+
				"arrObj.getType().getKind() : "+	arrObj.getType().getKind() , dan);
			
			dan.obj = Tab.noObj;
		}
		else {
			dan.obj = arrObj;
		}
	}
	
	@Override
	public void visit(Designator_elem de) {
		Obj arrObj = de.getDesignatorArrayName().obj;
		if(arrObj == Tab.noObj) {
			de.obj = Tab.noObj;
			//vec smo poslali gresku u dan
		}
		else if(!de.getExpr().struct.equals(Tab.intType)) {
			report_error("Indeks moze biti samo int vrednost", de);
			de.obj = Tab.noObj;
		}
		else {
			de.obj = new Obj(Obj.Elem, arrObj.getName() + "[$]", arrObj.getType().getElemType());
		}
	}
	
	@Override
	public void visit(DesignatorStatement_assign dsa) {
		int kind = dsa.getDesignator().obj.getKind();
		if(kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld) {
			report_error("Dodela u neodgovarajucu promenljivu: "+ dsa.getDesignator().obj.getName(), dsa);
		}
		else if(!dsa.getExpr().struct.assignableTo(dsa.getDesignator().obj.getType())){
			report_error("Neadekvatna dodela vrednosti u promenljivu: "+ dsa.getDesignator().obj.getName()
					+ " desni: "+dsa.getExpr().struct.getKind() + " levi: "+dsa.getDesignator().obj.getType().getKind(), dsa);
		}
	}
	
	@Override
	public void visit(DesignatorStatement_inc dsi) {
		int kind = dsi.getDesignator().obj.getKind();
		if(kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld) {
			report_error("Inkrement neodgovarajuce promenljive: "+ dsi.getDesignator().obj.getName(), dsi);
		}
		else if(!dsi.getDesignator().obj.getType().equals(Tab.intType)) {
			report_error("Inkrement ne int promenljive: " + dsi.getDesignator().obj.getName(), dsi);
		}
	
	}
	
	@Override
	public void visit(DesignatorStatement_dec dsd) {
		int kind = dsd.getDesignator().obj.getKind();
		if(kind != Obj.Var && kind != Obj.Elem && kind != Obj.Fld) {
			report_error("Dekrement neodgovarajuce promenljive: "+ dsd.getDesignator().obj.getName(), dsd);
		}
		else if(!dsd.getDesignator().obj.getType().equals(Tab.intType)) {
			report_error("Dekrement ne int promenljive: " + dsd.getDesignator().obj.getName(), dsd);
		}
	
	}
	
	@Override
	public void visit(DesignatorStatement_meth dsm) {
		if(dsm.getDesignator().obj.getKind() != Obj.Meth)
			report_error("Poziv neodgovarajuce metode: " + dsm.getDesignator().obj.getName(), dsm);
	}
	
	//statements
	
	@Override
	public void visit(SingleStatement_read ss_read) {
		Obj obj = ss_read.getDesignator().obj;
		if(obj.getKind() != Obj.Var && obj.getKind() != Obj.Fld && obj.getKind() != Obj.Elem) {
			report_error("Read operacija neodgovarajuce promenljive "+ obj.getName(), ss_read);
		}else if(!obj.getType().equals(Tab.intType) && !obj.getType().equals(Tab.chrObj) && !obj.getType().equals(boolType) ) {
			report_error("Read operacija ne int/char/bool promenljive "+ obj.getName(), ss_read);
		}
	}
	
	@Override
	public void visit(SingleStatement_print1 ss_print1) {
		Struct type = ss_print1.getExpr().struct;
		if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType) && !type.equals(setType)) {
			report_error("Print operacija ne int/char/bool/set izraza", ss_print1);
		}
	}
	
	@Override
	public void visit(SingleStatement_print2 ss_print2) {
		Struct type = ss_print2.getExpr().struct;
		if(!type.equals(Tab.intType) && !type.equals(Tab.charType) && !type.equals(boolType)) {
			report_error("Print operacija ne int/char/bool izraza", ss_print2);
		}
	}
	
	@Override
	public void visit(SingleStatement_return1 ss_return1) {
		returnHappend = true;
		returnedType = Tab.noType;
	}
	
	@Override
	public void visit(SingleStatement_return2 ss_return2) {
		returnHappend = true;
		returnedType = ss_return2.getExpr().struct;
	}
	
	@Override
	public void visit(DoTerm doTerm) {
		loopCnt++;
	}
	
	@Override
	public void visit(SingleStatement_do ss_do) {
		loopCnt--;
	}
	
	@Override
	public void visit(SingleStatement_break ss_break) {
		if(loopCnt == 0) {
			report_error("Break nije unutar petlje", ss_break);
		}
	}
	
	@Override
	public void visit(SingleStatement_continue ss_continue) {
		if(loopCnt == 0)
			report_error("Continue se ne nalazi unutar petlje.", ss_continue);
	}
	
	
	@Override
	public void visit(CondFact_expr cfd) {
		if(!cfd.getExpr().struct.equals(boolType)) {
			report_error("Logicki operand nije tipa bool ", cfd);
			cfd.struct = Tab.noType;
		}
		else {
			cfd.struct = boolType;
		}
	}
	
	@Override
	public void visit(CondFact_relop cfr) {
		Struct left = cfr.getExpr().struct;
		Struct right = cfr.getExpr1().struct;
		if(left.compatibleWith(right)) {
			if(left.isRefType() || right.isRefType()) {
				if(cfr.getRelop() instanceof Relop_eq || cfr.getRelop() instanceof Relop_neq) {
					cfr.struct = boolType;
				}
				else {
					report_error("Poredjenje ref tipova sa neodgovarajucim relacionim operatorom", cfr);
					cfr.struct = Tab.noType;
				}
			}
			else {
				cfr.struct = boolType;
			}
		}
		else {
			report_error("Logicki operandi nisu kompatibilni.", cfr);
			cfr.struct = Tab.noType;
		}
	}
	
	@Override
	public void visit(CondFactList_cf cfi) {
		cfi.struct = cfi.getCondFact().struct;
	}
	
	@Override
	public void visit(CondFactList_and cfa) {
		Struct left = cfa.getCondFactList().struct;
		Struct right = cfa.getCondFact().struct;
		if(left.equals(boolType)  && right.equals(boolType))
			cfa.struct = boolType;
		else {
			report_error("And operacija ne bool vrednosti", cfa);
			cfa.struct = Tab.noType;
			
		}
		
	}
	
	@Override
	public void visit(CondTerm ct) {
		ct.struct = ct.getCondFactList().struct;
	}
	
	@Override
	public void visit(CondTermList_ct ctt) {
		ctt.struct = ctt.getCondTerm().struct;
	}
	
	@Override
	public void visit(CondTermList_or cto) {
		Struct left = cto.getCondTermList().struct;
		Struct right = cto.getCondTerm().struct;
		if(left.equals(boolType)  && right.equals(boolType))
			cto.struct = boolType;
		else {
			report_error("Or operacija ne bool vrednosti", cto);
			cto.struct = Tab.noType;
			
		}
		
	}
	
	@Override
	public void visit(Condition c) {
		c.struct = c.getCondTermList().struct;
		if(!c.struct.equals(boolType))
			report_error("Uslov nije tipa bool.", c);
	}
	
	//Akt parametri
	
	@Override
	public void visit(ActParListStart apls) {
		actParLists.push(new ArrayList<>());
	}
	
	@Override
	public void visit(ActPar ap) {
		actParLists.peek().add(ap.getExpr().struct);
	}
	
	@Override
	public void visit(ActParList_rec aplr) {
		finalActParList = actParLists.pop();
	}
	
	@Override
	public void visit(ActParList_e actParList_e) {
		finalActParList = actParLists.pop();
	}
}
