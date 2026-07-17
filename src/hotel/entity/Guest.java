package hotel.entity;

public class Guest {
    private String cid;
    private String cname;
    private String gender;
    private String phone;

    public Guest() {}

    public Guest(String cid, String cname, String gender, String phone) {
        this.cid = cid;
        this.cname = cname;
        this.gender = gender;
        this.phone = phone;
    }

    public String getCid() { return cid; }
    public void setCid(String cid) { this.cid = cid; }
    public String getCname() { return cname; }
    public void setCname(String cname) { this.cname = cname; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
