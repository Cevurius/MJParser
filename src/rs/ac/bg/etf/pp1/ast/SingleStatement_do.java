// generated with ast extension for cup
// version 0.8
// 3/8/2025 12:5:39


package rs.ac.bg.etf.pp1.ast;

public class SingleStatement_do extends SingleStatement {

    private DoTerm DoTerm;
    private Statement Statement;
    private While While;
    private ConditionStatement ConditionStatement;

    public SingleStatement_do (DoTerm DoTerm, Statement Statement, While While, ConditionStatement ConditionStatement) {
        this.DoTerm=DoTerm;
        if(DoTerm!=null) DoTerm.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
        this.While=While;
        if(While!=null) While.setParent(this);
        this.ConditionStatement=ConditionStatement;
        if(ConditionStatement!=null) ConditionStatement.setParent(this);
    }

    public DoTerm getDoTerm() {
        return DoTerm;
    }

    public void setDoTerm(DoTerm DoTerm) {
        this.DoTerm=DoTerm;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public While getWhile() {
        return While;
    }

    public void setWhile(While While) {
        this.While=While;
    }

    public ConditionStatement getConditionStatement() {
        return ConditionStatement;
    }

    public void setConditionStatement(ConditionStatement ConditionStatement) {
        this.ConditionStatement=ConditionStatement;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(DoTerm!=null) DoTerm.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
        if(While!=null) While.accept(visitor);
        if(ConditionStatement!=null) ConditionStatement.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(DoTerm!=null) DoTerm.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
        if(While!=null) While.traverseTopDown(visitor);
        if(ConditionStatement!=null) ConditionStatement.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(DoTerm!=null) DoTerm.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        if(While!=null) While.traverseBottomUp(visitor);
        if(ConditionStatement!=null) ConditionStatement.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("SingleStatement_do(\n");

        if(DoTerm!=null)
            buffer.append(DoTerm.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(While!=null)
            buffer.append(While.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ConditionStatement!=null)
            buffer.append(ConditionStatement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [SingleStatement_do]");
        return buffer.toString();
    }
}
