package hotel.entity;

import java.time.LocalDateTime;

public class Stay {
    private int sid;
    private LocalDateTime cin;
    private LocalDateTime coutPre;
    private LocalDateTime coutAct;
    private String state;
    private double deposit;
    private String note;
    private String cid;
    private String cname;   // 联表
    private String rid;
    private String rstate;  // 联表

    public Stay() {}

    public int getSid() { return sid; }
    public void setSid(int sid) { this.sid = sid; }
    public LocalDateTime getCin() { return cin; }
    public void setCin(LocalDateTime cin) { this.cin = cin; }
    public LocalDateTime getCoutPre() { return coutPre; }
    public void setCoutPre(LocalDateTime coutPre) { this.coutPre = coutPre; }
    public LocalDateTime getCoutAct() { return coutAct; }
    public void setCoutAct(LocalDateTime coutAct) { this.coutAct = coutAct; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public double getDeposit() { return deposit; }
    public void setDeposit(double deposit) { this.deposit = deposit; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getCid() { return cid; }
    public void setCid(String cid) { this.cid = cid; }
    public String getCname() { return cname; }
    public void setCname(String cname) { this.cname = cname; }
    public String getRid() { return rid; }
    public void setRid(String rid) { this.rid = rid; }
    public String getRstate() { return rstate; }
    public void setRstate(String rstate) { this.rstate = rstate; }
}
