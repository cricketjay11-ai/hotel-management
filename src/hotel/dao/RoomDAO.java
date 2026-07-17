package hotel.dao;

import hotel.entity.Room;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class RoomDAO {

    // 分页查询房间（加分项：分页）
    public List<Room> findByPage(int page, int size) {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.*, t.Tname FROM Room r JOIN RType t ON r.Tid=t.Tid LIMIT ? OFFSET ?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, size);
            ps.setInt(2, (page - 1) * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Room r = new Room();
                    r.setRid(rs.getString("Rid"));
                    r.setFloor(rs.getInt("Floor"));
                    r.setState(rs.getString("State"));
                    r.setNote(rs.getString("Note"));
                    r.setTid(rs.getInt("Tid"));
                    r.setTname(rs.getString("Tname"));
                    list.add(r);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // 总记录数（分页用）
    public int count() {
        String sql = "SELECT COUNT(*) FROM Room";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // 空闲房间（用 Stream 过滤）
    public List<Room> findFree() {
        return findAll().stream()
                .filter(r -> "空闲".equals(r.getState()))
                .collect(Collectors.toList());
    }

    public List<Room> findAll() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT r.*, t.Tname FROM Room r JOIN RType t ON r.Tid=t.Tid";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Room r = new Room();
                r.setRid(rs.getString("Rid"));
                r.setFloor(rs.getInt("Floor"));
                r.setState(rs.getString("State"));
                r.setNote(rs.getString("Note"));
                r.setTid(rs.getInt("Tid"));
                r.setTname(rs.getString("Tname"));
                list.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Room findById(String rid) {
        String sql = "SELECT r.*, t.Tname FROM Room r JOIN RType t ON r.Tid=t.Tid WHERE r.Rid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Room r = new Room();
                    r.setRid(rs.getString("Rid"));
                    r.setFloor(rs.getInt("Floor"));
                    r.setState(rs.getString("State"));
                    r.setNote(rs.getString("Note"));
                    r.setTid(rs.getInt("Tid"));
                    r.setTname(rs.getString("Tname"));
                    return r;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // 添加房间
    public boolean insert(Room r) {
        String sql = "INSERT INTO Room (Rid, Floor, State, Note, Tid) VALUES (?,?,?,?,?)";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getRid());
            ps.setInt(2, r.getFloor());
            ps.setString(3, r.getState());
            ps.setString(4, r.getNote());
            ps.setInt(5, r.getTid());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Room r) {
        String sql = "UPDATE Room SET Floor=?, State=?, Note=?, Tid=? WHERE Rid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getFloor());
            ps.setString(2, r.getState());
            ps.setString(3, r.getNote());
            ps.setInt(4, r.getTid());
            ps.setString(5, r.getRid());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean updateState(String rid, String state) {
        String sql = "UPDATE Room SET State=? WHERE Rid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, state);
            ps.setString(2, rid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // 完成打扫：将"打扫中"的房间改回"空闲"
    public boolean finishCleaning(String rid) {
        String sql = "UPDATE Room SET State='空闲' WHERE Rid=? AND State='打扫中'";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, rid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Stream 统计各状态房间数
    public Map<String, Long> countByState() {
        return findAll().stream()
                .collect(Collectors.groupingBy(Room::getState, Collectors.counting()));
    }
}
