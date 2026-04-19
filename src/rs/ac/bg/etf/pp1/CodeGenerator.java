package rs.ac.bg.etf.pp1;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import rs.ac.bg.etf.pp1.ast.*;
import rs.etf.pp1.mj.runtime.Code;
import rs.etf.pp1.symboltable.Tab;
import rs.etf.pp1.symboltable.concepts.Obj;
import rs.etf.pp1.symboltable.concepts.Struct;

public class CodeGenerator extends VisitorAdaptor {

    private int mainPC;
    private int temp = 4;

    public int getmainPc() {
        return mainPC;
    }

    private void initializePredeclaredMethods() {
        // ord/chr kao identitet nad argumentom
        Obj ordMethod = Tab.find("ord");
        Obj chrMethod = Tab.find("chr");
        ordMethod.setAdr(Code.pc);
        chrMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.exit);
        Code.put(Code.return_);

        // len(arr) = arraylength(arr) - 1 (pošto koristimo +1 slot za kap)
        Obj lenMethod = Tab.find("len");
        lenMethod.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(1);
        Code.put(1);
        Code.put(Code.load_n);
        Code.put(Code.arraylength);
        Code.loadConst(1);
        Code.put(Code.sub);
        Code.put(Code.exit);
        Code.put(Code.return_);

        // add(set, elem) — bez povratne vrednosti
        Obj addMethod = Tab.find("add");
        addMethod.setAdr(Code.pc);

        // params: L0=set, L1=elem
        // locals: L2=i, L3=cap (L4 ne koristimo)
        Code.put(Code.enter);
        Code.put(2);  // params
        Code.put(5);  // locals

        // L3 = cap = set[0]
        Code.put(Code.load); Code.put(0);
        Code.loadConst(0);
        Code.put(Code.aload);
        Code.put(Code.store); Code.put(3);

        // L2 = 1
        Code.loadConst(1);
        Code.put(Code.store); Code.put(2);

        int loop = Code.pc;

        // while (i <= cap) ...
        Code.put(Code.load); Code.put(2);
        Code.put(Code.load); Code.put(3);
        Code.putFalseJump(Code.le, 0);
        int jEndScan = Code.pc - 2;

        // if (set[i] == elem) -> duplicate
        Code.put(Code.load); Code.put(0);   // set
        Code.put(Code.load); Code.put(2);   // i
        Code.put(Code.aload);               // set[i]
        Code.put(Code.load); Code.put(1);   // elem
        Code.putFalseJump(Code.ne, 0);      // skok ako NISU jednaki
        int jDupFound = Code.pc - 2;

        // i++
        Code.put(Code.load); Code.put(2);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.put(Code.store); Code.put(2);

        Code.putJump(loop);

        // --- kraj skeniranja, nema duplikata ---
        Code.fixup(jEndScan);

        // provera prostora: cap < arraylength(set) - 1 ?
        Code.put(Code.load); Code.put(3);   // cap
        Code.put(Code.load); Code.put(0);   // set
        Code.put(Code.arraylength);
        Code.loadConst(1);
        Code.put(Code.sub);
        Code.putFalseJump(Code.lt, 0);
        int jNoSpace = Code.pc - 2;

        // cap = cap + 1
        Code.put(Code.load); Code.put(3);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.put(Code.store); Code.put(3);

        // set[0] = cap
        Code.put(Code.load); Code.put(0);
        Code.loadConst(0);
        Code.put(Code.load); Code.put(3);
        Code.put(Code.astore);

        // set[cap] = elem
        Code.put(Code.load); Code.put(0);
        Code.put(Code.load); Code.put(3);
        Code.put(Code.load); Code.put(1);
        Code.put(Code.astore);

        Code.put(Code.exit);
        Code.put(Code.return_);

        // duplicate -> izlaz
        Code.fixup(jDupFound);
        Code.put(Code.exit);
        Code.put(Code.return_);

        // nema mesta -> izlaz
        Code.fixup(jNoSpace);
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    CodeGenerator() {
        this.initializePredeclaredMethods();
    }

    @Override
    public void visit(ProgName pn) {
        Obj addMethod = Tab.find("add");
        Obj addAllMethod = Tab.find("addAll");
        addAllMethod.setAdr(Code.pc);

        // addAll(set, niz)
        // params = 2, locals = 5 (L2=i, L3=cap; ostali nisu bitni)
        Code.put(Code.enter);
        Code.put(2);
        Code.put(5);

        // L3 = cap = niz[0]
        Code.put(Code.load); Code.put(1);
        Code.loadConst(0);
        Code.put(Code.aload);
        Code.put(Code.store); Code.put(3);

        // L2 = 1
        Code.loadConst(1);
        Code.put(Code.store); Code.put(2);

        int loop = Code.pc;

        // while (i <= cap) ...
        Code.put(Code.load); Code.put(2);
        Code.put(Code.load); Code.put(3);
        Code.putFalseJump(Code.le, 0);
        int jEnd = Code.pc - 2;

        // add(set, niz[i])
        Code.put(Code.load); Code.put(0);   // set
        Code.put(Code.load); Code.put(1);   // niz
        Code.put(Code.load); Code.put(2);   // i
        Code.put(Code.aload);               // elem

        int off = addMethod.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(off);

        // i++
        Code.put(Code.load); Code.put(2);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.put(Code.store); Code.put(2);

        Code.putJump(loop);

        Code.fixup(jEnd);
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    // methods

    @Override
    public void visit(MethodType_v mv) {
        mv.obj.setAdr(Code.pc);
        if (mv.getI1().equalsIgnoreCase("main")) {
            this.mainPC = Code.pc;
        }
        Code.put(Code.enter);
        Code.put(mv.obj.getLevel()); // #params
        Code.put(5);                 // #locals
    }

    @Override
    public void visit(MethodType_t mt) {
        mt.obj.setAdr(Code.pc);
        Code.put(Code.enter);
        Code.put(mt.obj.getLevel()); // #params
        Code.put(5);                 // #locals
    }

    @Override
    public void visit(MethodDecl md) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    // factors

    @Override
    public void visit(FactorSub_n fn) { Code.loadConst(fn.getN1()); }

    @Override
    public void visit(FactorSub_c fc) { Code.loadConst(fc.getC1()); }

    @Override
    public void visit(FactorSub_b fb) { Code.loadConst(fb.getB1()); }

    @Override
    public void visit(FactorSub_var fsv) { Code.load(fsv.getDesignator().obj); }

    @Override
    public void visit(Factor f) {
        if (f.getUnary() instanceof Unary_m) {
            Code.put(Code.neg);
        }
    }

    @Override
    public void visit(FactorSub_new_array fna) {
        Struct setType = Tab.find("set").getType();

        if (fna.struct == setType) {
            // set: dužina + 1 i byte element tip
            Code.loadConst(1);
            Code.put(Code.add);
            Code.put(Code.newarray);
            Code.put(1);
        } else {
            // običan niz: +1 slot za kapacitet na [0]
            Code.loadConst(1);
            Code.put(Code.add);
            Code.put(Code.newarray);
            if (fna.getType().struct.equals(Tab.charType)) {
                Code.put(0);
            } else {
                Code.put(1);
            }
        }
    }

    @Override
    public void visit(FactorSub_meth factorSub_meth) {
        int offset = factorSub_meth.getDesignator().obj.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(offset);
    }

    @Override
    public void visit(FactorSub_setop fss) {
        Obj left  = fss.getDesignator().obj;
        Obj right = fss.getDesignator1().obj;
        Obj addAllMethod = Tab.find("addAll");

        // alociraj s3: len(left) + len(right) - 1 (bezbedno dovoljno)
        Code.load(left);
        Code.put(Code.arraylength);
        Code.load(right);
        Code.put(Code.arraylength);
        Code.put(Code.add);
        Code.loadConst(1);
        Code.put(Code.sub);
        Code.put(Code.newarray);
        Code.put(1);

        // init s3[0] = 0
        Code.put(Code.dup);
        Code.loadConst(0);
        Code.loadConst(0);
        Code.put(Code.astore);

        // sačuvaj s3 u L2
        Code.put(Code.store); Code.put(2);

        // addAll(s3, left)
        Code.put(Code.load); Code.put(2);
        Code.load(left);
        int offset = addAllMethod.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(offset);

        // addAll(s3, right)
        Code.put(Code.load); Code.put(2);
        Code.load(right);
        offset = addAllMethod.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(offset);

        // rezultat izraza: s3 na steku
        Code.put(Code.load); Code.put(2);
    }

    @Override
    public void visit(FactorSub_map fsm) {
        Obj func = fsm.getDesignator().obj;   // funkcija f(int)->int
        Obj arr  = fsm.getDesignator1().obj;  // niz

        // Lokali:
        // L1 = kap (arr[0])
        // L2 = i (1..kap)
        // L3 = arrAdr
        // L4 = akumulator (temp)

        // temp = 0
        Code.loadConst(0);
        Code.put(Code.store); Code.put(4);

        // i = 1
        Code.loadConst(1);
        Code.put(Code.store); Code.put(2);

        // L3 = arrAdr
        Code.load(arr);
        Code.put(Code.store); Code.put(3);

        // L1 = kap = arr[0]
        Code.put(Code.load); Code.put(3);
        Code.loadConst(0);
        Code.put(Code.aload);
        Code.put(Code.store); Code.put(1);

        int loop = Code.pc;

        // while (i <= kap)
        Code.put(Code.load); Code.put(2);   // i
        Code.put(Code.load); Code.put(1);   // kap
        Code.putFalseJump(Code.le, 0);
        int jEnd = Code.pc - 2;

        // elem = arr[i]
        Code.put(Code.load); Code.put(3);   // arrAdr
        Code.put(Code.load); Code.put(2);   // i
        Code.put(Code.aload);               // [elem]

        // result = f(elem)
        int off = func.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(off);                     // [result]

        // temp = temp + result   (bez korišćenja L5)
        Code.put(Code.load); Code.put(4);   // [result, temp]
        Code.put(Code.add);                 // [sum]
        Code.put(Code.store); Code.put(4);  // temp = sum

        // i++
        Code.put(Code.load); Code.put(2);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.put(Code.store); Code.put(2);

        Code.putJump(loop);

        Code.fixup(jEnd);

        // vrednost izraza: temp na steku
        Code.put(Code.load); Code.put(4);
    }

    // terms

    @Override
    public void visit(AddopTermList_add atl) {
        if (atl.getAddop() instanceof Addop_plus) {
            Code.put(Code.add);
        } else if (atl.getAddop() instanceof Addop_minus) {
            Code.put(Code.sub);
        }
    }

    @Override
    public void visit(MulopFactorList_mul mfl) {
        if (mfl.getMulop() instanceof Mulop_mul) {
            Code.put(Code.mul);
        } else if (mfl.getMulop() instanceof Mulop_div) {
            Code.put(Code.div);
        } else if (mfl.getMulop() instanceof Mulop_mod) {
            Code.put(Code.rem);
        }
    }

    // designator helpers

    @Override
    public void visit(Designator_elem de) {
        // indeks +1 zbog kap-slota na [0]
        Code.loadConst(1);
        Code.put(Code.add);
    }

    @Override
    public void visit(DesignatorArrayName da) {
        Code.load(da.obj);
    }

    @Override
    public void visit(DesignatorStatement_assign dsa) {
        if (dsa.getDesignator().obj.getKind() == Obj.Elem) {
            Code.put(Code.store); Code.put(3);  // newVal -> L3
            Code.put(Code.store); Code.put(2);  // index+1 -> L2

            Code.put(Code.dup);
            Code.loadConst(0);
            Code.put(Code.aload);               // adr[0]

            Code.put(Code.dup2);                // adr, adr[0], adr, adr[0]
            Code.put(Code.load); Code.put(2);   // ..., idx

            Code.putFalseJump(Code.ge, 0);      // ako idx <= adr[0], ući ćemo u if za update cap
            int preskoci = Code.pc - 2;

            Code.put(Code.pop);                 // ... (čisti višak)

            Code.putJump(0);
            int breakpoint = Code.pc - 2;
            Code.fixup(preskoci);

            Code.loadConst(0);
            Code.put(Code.load); Code.put(2);   // cnt = idx
            Code.put(Code.astore);              // adr[0] = cnt

            Code.fixup(breakpoint);
            Code.put(Code.pop);                 // očisti

            // adr, id, newVal
            Code.put(Code.load); Code.put(2);
            Code.put(Code.load); Code.put(3);
            Code.store(dsa.getDesignator().obj);
        } else {
            Code.store(dsa.getDesignator().obj);
        }
    }

    @Override
    public void visit(DesignatorStatement_meth dsm) {
        int offset = dsm.getDesignator().obj.getAdr() - Code.pc;
        Code.put(Code.call);
        Code.put2(offset);
        if (dsm.getDesignator().obj.getType() != Tab.noType) Code.put(Code.pop);
    }

    @Override
    public void visit(DesignatorStatement_inc dsi) {
        if (dsi.getDesignator().obj.getKind() == Obj.Elem) Code.put(Code.dup2);
        Code.load(dsi.getDesignator().obj);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.store(dsi.getDesignator().obj);
    }

    @Override
    public void visit(DesignatorStatement_dec dsd) {
        if (dsd.getDesignator().obj.getKind() == Obj.Elem) Code.put(Code.dup2);
        Code.load(dsd.getDesignator().obj);
        Code.loadConst(1);
        Code.put(Code.sub);
        Code.store(dsd.getDesignator().obj);
    }

    // statements

    @Override
    public void visit(SingleStatement_print1 sp) {
        Struct t = sp.getExpr().struct;

        if (t.equals(Tab.charType)) {
            Code.loadConst(0);
            Code.put(Code.bprint);
            return;
        }

        if (!t.equals(Tab.find("set").getType())) {
            Code.loadConst(0);
            Code.put(Code.print);
            return;
        }

        // --- print(set) ---
        // uzmi set sa steka u L3
        Code.put(Code.store); Code.put(3);

        // cap = set[0] -> L2
        Code.put(Code.load); Code.put(3);
        Code.loadConst(0);
        Code.put(Code.aload);
        Code.put(Code.store); Code.put(2);

        // i = 1 -> L1
        Code.loadConst(1);
        Code.put(Code.store); Code.put(1);

        int loopPrint = Code.pc;

        // while (i <= cap)
        Code.put(Code.load); Code.put(1);
        Code.put(Code.load); Code.put(2);
        Code.putFalseJump(Code.le, 0);
        int jumpIfEnd = Code.pc - 2;

        // elem = set[i]
        Code.put(Code.load); Code.put(3);
        Code.put(Code.load); Code.put(1);
        Code.put(Code.aload);

        // print elem + space
        Code.loadConst(0);
        Code.put(Code.print);
        Code.loadConst(32);
        Code.loadConst(0);
        Code.put(Code.bprint);

        // i++
        Code.put(Code.load); Code.put(1);
        Code.loadConst(1);
        Code.put(Code.add);
        Code.put(Code.store); Code.put(1);

        Code.putJump(loopPrint);

        Code.fixup(jumpIfEnd);
        // ništa ne ostavljamo na steku
    }

    @Override
    public void visit(SingleStatement_print2 sp) {
        Code.loadConst(sp.getN2());
        if (sp.getExpr().struct.equals(Tab.charType)) Code.put(Code.bprint);
        else Code.put(Code.print);
    }

    @Override
    public void visit(SingleStatement_return1 ssr) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    @Override
    public void visit(SingleStatement_return2 ssr) {
        Code.put(Code.exit);
        Code.put(Code.return_);
    }

    @Override
    public void visit(SingleStatement_read ssr) {
        if (ssr.getDesignator().obj.getType().equals(Tab.charType)) Code.put(Code.bread);
        else Code.put(Code.read);
        Code.store(ssr.getDesignator().obj);
    }

    private int returnRelOp(Relop relop) {
        if (relop instanceof Relop_eq)  return Code.eq;
        if (relop instanceof Relop_neq) return Code.ne;
        if (relop instanceof Relop_lt)  return Code.lt;
        if (relop instanceof Relop_lte) return Code.le;
        if (relop instanceof Relop_gt)  return Code.gt;
        if (relop instanceof Relop_gte) return Code.ge;
        return 0;
    }

    // conditions

    private Stack<Integer> skipCondFact = new Stack<>();
    private Stack<Integer> skipCondition = new Stack<>();
    private Stack<Integer> skipThen = new Stack<>();
    private Stack<Integer> skipElse = new Stack<>();

    @Override
    public void visit(CondFact_expr expr) {
        Code.loadConst(0);
        Code.putFalseJump(Code.ne, 0);
        skipCondFact.push(Code.pc - 2);
    }

    @Override
    public void visit(CondFact_relop cf) {
        Code.putFalseJump(returnRelOp(cf.getRelop()), 0);
        skipCondFact.push(Code.pc - 2);
    }

    @Override
    public void visit(CondTerm ct) {
        Code.putJump(0);
        skipCondition.push(Code.pc - 2);

        while (!skipCondFact.empty()) Code.fixup(skipCondFact.pop());
    }

    @Override
    public void visit(Condition c) {
        Code.putJump(0);
        skipThen.push(Code.pc - 2);

        while (!skipCondition.empty()) Code.fixup(skipCondition.pop());
    }

    @Override
    public void visit(Else_2 elseStmt_no) {
        Code.fixup(skipThen.pop());
    }

    @Override
    public void visit(Else_ else_) {
        Code.putJump(0);
        skipElse.push(Code.pc - 2);
        Code.fixup(skipThen.pop());
    }

    @Override
    public void visit(Else_1 elseStmt_yes) {
        Code.fixup(skipElse.pop());
    }

    private Stack<List<Integer>> breakJump = new Stack<>();
    private Stack<List<Integer>> continueJumps = new Stack<>();
    private Stack<List<Integer>> condFalseJump = new Stack<>();

    private Stack<Integer> doBegin = new Stack<>();

    @Override
    public void visit(DoTerm doNonterm) {
        doBegin.push(Code.pc);
        breakJump.push(new ArrayList<Integer>());
        continueJumps.push(new ArrayList<Integer>());
    }

    @Override
    public void visit(SingleStatement_do singleStatement_do) {
        Code.putJump(doBegin.pop());

        int adr = skipThen.pop();
        if (adr != -1) Code.fixup(adr);

        while (!breakJump.peek().isEmpty()) Code.fixup(breakJump.peek().remove(0));
        breakJump.pop();
    }

    @Override
    public void visit(SingleStatement_break singleStatement_break) {
        Code.putJump(0);
        breakJump.peek().add(Code.pc - 2);
    }

    @Override
    public void visit(SingleStatement_continue singleStatement_continue) {
        Code.putJump(0);
        continueJumps.peek().add(Code.pc - 2);
    }

    @Override
    public void visit(While_ whileNonterm) {
        while (!continueJumps.peek().isEmpty()) Code.fixup(continueJumps.peek().remove(0));
        continueJumps.pop();
    }

    @Override
    public void visit(ConditionStatement_e cse) {
        // simulacija "uslov true" — upiši dummy u skipThen
        skipThen.push(-1);
    }
}
