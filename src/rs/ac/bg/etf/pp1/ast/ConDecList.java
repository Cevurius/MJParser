// generated with ast extension for cup
// version 0.8
// 3/8/2025 12:5:39


package rs.ac.bg.etf.pp1.ast;

public class ConDecList implements SyntaxNode {

    private SyntaxNode parent;
    private int line;
    private Type Type;
    private ConDec ConDec;
    private ConDecMore ConDecMore;

    public ConDecList (Type Type, ConDec ConDec, ConDecMore ConDecMore) {
        this.Type=Type;
        if(Type!=null) Type.setParent(this);
        this.ConDec=ConDec;
        if(ConDec!=null) ConDec.setParent(this);
        this.ConDecMore=ConDecMore;
        if(ConDecMore!=null) ConDecMore.setParent(this);
    }

    public Type getType() {
        return Type;
    }

    public void setType(Type Type) {
        this.Type=Type;
    }

    public ConDec getConDec() {
        return ConDec;
    }

    public void setConDec(ConDec ConDec) {
        this.ConDec=ConDec;
    }

    public ConDecMore getConDecMore() {
        return ConDecMore;
    }

    public void setConDecMore(ConDecMore ConDecMore) {
        this.ConDecMore=ConDecMore;
    }

    public SyntaxNode getParent() {
        return parent;
    }

    public void setParent(SyntaxNode parent) {
        this.parent=parent;
    }

    public int getLine() {
        return line;
    }

    public void setLine(int line) {
        this.line=line;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(Type!=null) Type.accept(visitor);
        if(ConDec!=null) ConDec.accept(visitor);
        if(ConDecMore!=null) ConDecMore.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(Type!=null) Type.traverseTopDown(visitor);
        if(ConDec!=null) ConDec.traverseTopDown(visitor);
        if(ConDecMore!=null) ConDecMore.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(Type!=null) Type.traverseBottomUp(visitor);
        if(ConDec!=null) ConDec.traverseBottomUp(visitor);
        if(ConDecMore!=null) ConDecMore.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("ConDecList(\n");

        if(Type!=null)
            buffer.append(Type.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ConDec!=null)
            buffer.append(ConDec.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(ConDecMore!=null)
            buffer.append(ConDecMore.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [ConDecList]");
        return buffer.toString();
    }
}
