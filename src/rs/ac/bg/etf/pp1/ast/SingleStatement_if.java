// generated with ast extension for cup
// version 0.8
// 3/8/2025 12:5:39


package rs.ac.bg.etf.pp1.ast;

public class SingleStatement_if extends SingleStatement {

    private ConditionStatement ConditionStatement;
    private Statement Statement;
    private ElseSt ElseSt;

    public SingleStatement_if (ConditionStatement ConditionStatement, Statement Statement, ElseSt ElseSt) {
        this.ConditionStatement=ConditionStatement;
        if(ConditionStatement!=null) ConditionStatement.setParent(this);
        this.Statement=Statement;
        if(Statement!=null) Statement.setParent(this);
        this.ElseSt=ElseSt;
        if(ElseSt!=null) ElseSt.setParent(this);
    }

    public ConditionStatement getConditionStatement() {
        return ConditionStatement;
    }

    public void setConditionStatement(ConditionStatement ConditionStatement) {
        this.ConditionStatement=ConditionStatement;
    }

    public Statement getStatement() {
        return Statement;
    }

    public void setStatement(Statement Statement) {
        this.Statement=Statement;
    }

    public ElseSt getElseSt() {
        return ElseSt;
    }

    public void setElseSt(ElseSt ElseSt) {
        this.ElseSt=ElseSt;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(ConditionStatement!=null) ConditionStatement.accept(visitor);
        if(Statement!=null) Statement.accept(visitor);
        if(ElseSt!=null) ElseSt.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(ConditionStatement!=null) ConditionStatement.traverseTopDown(visitor);
        if(Statement!=null) Statement.traverseTopDown(visitor);
        if(ElseSt!=null) ElseSt.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(ConditionStatement!=null) ConditionStatement.traverseBottomUp(visitor);
        if(Statement!=null) Statement.traverseBottomUp(visitor);
        if(ElseSt!=null) ElseSt.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("SingleStatement_if(\n");

        if(ConditionStatement!=null)
            buffer.append(ConditionStatement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(Statement!=null)
            buffer.append(Statement.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ElseSt!=null)
            buffer.append(ElseSt.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [SingleStatement_if]");
        return buffer.toString();
    }
}
