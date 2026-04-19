// generated with ast extension for cup
// version 0.8
// 3/8/2025 12:5:39


package rs.ac.bg.etf.pp1.ast;

public class VarDecListRec_r extends VarDecListRec {

    private VarDecListRec VarDecListRec;
    private VarDecList VarDecList;

    public VarDecListRec_r (VarDecListRec VarDecListRec, VarDecList VarDecList) {
        this.VarDecListRec=VarDecListRec;
        if(VarDecListRec!=null) VarDecListRec.setParent(this);
        this.VarDecList=VarDecList;
        if(VarDecList!=null) VarDecList.setParent(this);
    }

    public VarDecListRec getVarDecListRec() {
        return VarDecListRec;
    }

    public void setVarDecListRec(VarDecListRec VarDecListRec) {
        this.VarDecListRec=VarDecListRec;
    }

    public VarDecList getVarDecList() {
        return VarDecList;
    }

    public void setVarDecList(VarDecList VarDecList) {
        this.VarDecList=VarDecList;
    }

    public void accept(Visitor visitor) {
        visitor.visit(this);
    }

    public void childrenAccept(Visitor visitor) {
        if(VarDecListRec!=null) VarDecListRec.accept(visitor);
        if(VarDecList!=null) VarDecList.accept(visitor);
    }

    public void traverseTopDown(Visitor visitor) {
        accept(visitor);
        if(VarDecListRec!=null) VarDecListRec.traverseTopDown(visitor);
        if(VarDecList!=null) VarDecList.traverseTopDown(visitor);
    }

    public void traverseBottomUp(Visitor visitor) {
        if(VarDecListRec!=null) VarDecListRec.traverseBottomUp(visitor);
        if(VarDecList!=null) VarDecList.traverseBottomUp(visitor);
        accept(visitor);
    }

    public String toString(String tab) {
        StringBuffer buffer=new StringBuffer();
        buffer.append(tab);
        buffer.append("VarDecListRec_r(\n");

        if(VarDecListRec!=null)
            buffer.append(VarDecListRec.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        if(VarDecList!=null)
            buffer.append(VarDecList.toString("  "+tab));
        else
            buffer.append(tab+"  null");
        buffer.append("\n");

        buffer.append(tab);
        buffer.append(") [VarDecListRec_r]");
        return buffer.toString();
    }
}
