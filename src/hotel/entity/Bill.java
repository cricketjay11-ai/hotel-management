package hotel.entity;

import java.time.LocalDateTime;

public class Bill {
    private int bid;
    private String btype;
    private double amount;
    private LocalDateTime btime;
    private int paid;
    private int sid;

    public Bill() {}

    public int getBid() { return bid; }
    public void setBid(int bid) { this.bid = bid; }
    public String getBtype() { return btype; }
    public void setBtype(String btype) { this.btype = btype; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public LocalDateTime getBtime() { return btime; }
    public void setBtime(LocalDateTime btime) { this.btime = btime; }
    public int getPaid() { return paid; }
    public void setPaid(int paid) { this.paid = paid; }
    public int getSid() { return sid; }
    public void setSid(int sid) { this.sid = sid; }
}
