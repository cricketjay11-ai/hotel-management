package hotel.entity;

public class RType {
    private int tid;
    private String tname;
    private double price;
    private int cap;
    private String desp;

    public RType() {}

    public RType(int tid, String tname, double price, int cap, String desp) {
        this.tid = tid;
        this.tname = tname;
        this.price = price;
        this.cap = cap;
        this.desp = desp;
    }

    public int getTid() { return tid; }
    public void setTid(int tid) { this.tid = tid; }
    public String getTname() { return tname; }
    public void setTname(String tname) { this.tname = tname; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getCap() { return cap; }
    public void setCap(int cap) { this.cap = cap; }
    public String getDesp() { return desp; }
    public void setDesp(String desp) { this.desp = desp; }

    @Override
    public String toString() {
        return tname + " (¥" + price + "/天)";
    }
}
