package hotel.entity;

public class Room {
    private String rid;
    private int floor;
    private String state;
    private String note;
    private int tid;
    private String tname;  // 联表查询时用

    public Room() {}

    public Room(String rid, int floor, String state, String note, int tid) {
        this.rid = rid;
        this.floor = floor;
        this.state = state;
        this.note = note;
        this.tid = tid;
    }

    public String getRid() { return rid; }
    public void setRid(String rid) { this.rid = rid; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public int getTid() { return tid; }
    public void setTid(int tid) { this.tid = tid; }
    public String getTname() { return tname; }
    public void setTname(String tname) { this.tname = tname; }
}
