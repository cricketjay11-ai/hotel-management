package hotel.dao;

import hotel.entity.Stay;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;

public class StayDAO {

    // 分页查询（加分项：分页）
    public List<Stay> findByPage(int page, int size) {
        List<Stay> list = new ArrayList<>();
        String sql = "SELECT s.*, g.Cname, r.State AS RState FROM Stay s " +
                     "JOIN Guest g ON s.Cid=g.Cid " +
                     "JOIN Room r ON s.Rid=r.Rid " +
                     "ORDER BY s.Sid DESC LIMIT ? OFFSET ?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, size);
            ps.setInt(2, (page - 1) * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM Stay";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // 按状态过滤（Stream 加分项）
    public List<Stay> findByState(String state) {
        return findAll().stream()
                .filter(s -> state.equals(s.getState()))
                .toList();
    }

    public List<Stay> findAll() {
        List<Stay> list = new ArrayList<>();
        String sql = "SELECT s.*, g.Cname, r.State AS RState FROM Stay s " +
                     "JOIN Guest g ON s.Cid=g.Cid " +
                     "JOIN Room r ON s.Rid=r.Rid " +
                     "ORDER BY s.Sid DESC";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Stay findById(int sid) {
        String sql = "SELECT s.*, g.Cname, r.State AS RState FROM Stay s " +
                     "JOIN Guest g ON s.Cid=g.Cid " +
                     "JOIN Room r ON s.Rid=r.Rid WHERE s.Sid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int insert(Stay s) {
        String sql = "INSERT INTO Stay (Cin, CoutPre, CoutAct, State, Deposit, Note, Cid, Rid) " +
                     "VALUES (?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setTimestamp(1, Timestamp.valueOf(s.getCin()));
            ps.setTimestamp(2, Timestamp.valueOf(s.getCoutPre()));
            ps.setTimestamp(3, s.getCoutAct() != null ? Timestamp.valueOf(s.getCoutAct()) : null);
            ps.setString(4, s.getState());
            ps.setDouble(5, s.getDeposit());
            ps.setString(6, s.getNote());
            ps.setString(7, s.getCid());
            ps.setString(8, s.getRid());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    // 退房：更新状态 + 实际退房时间
    public boolean checkout(int sid) {
        String sql = "UPDATE Stay SET State='已退房', CoutAct=NOW() WHERE Sid=? AND State='已入住'";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // 延长入住：把预计退房时间往后推指定天数
    public boolean extendStay(int sid, int days) {
        String sql = "UPDATE Stay SET CoutPre=DATE_ADD(CoutPre, INTERVAL ? DAY) WHERE Sid=? AND State='已入住'";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, days);
            ps.setInt(2, sid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // 修改入住：更换房间 + 调整预计退房时间
    public boolean updateStay(int sid, String newRid, LocalDateTime newCoutPre) {
        String sql = "UPDATE Stay SET Rid=?, CoutPre=? WHERE Sid=? AND State='已入住'";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, newRid);
            ps.setTimestamp(2, Timestamp.valueOf(newCoutPre));
            ps.setInt(3, sid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // 取消预订
    public boolean cancel(int sid) {
        String sql = "UPDATE Stay SET State='已取消' WHERE Sid=? AND State='已预订'";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private Stay mapRow(ResultSet rs) throws SQLException {
        Stay s = new Stay();
        s.setSid(rs.getInt("Sid"));
        Timestamp cinTs = rs.getTimestamp("Cin");
        if (cinTs != null) s.setCin(cinTs.toLocalDateTime());
        Timestamp preTs = rs.getTimestamp("CoutPre");
        if (preTs != null) s.setCoutPre(preTs.toLocalDateTime());
        Timestamp actTs = rs.getTimestamp("CoutAct");
        if (actTs != null) s.setCoutAct(actTs.toLocalDateTime());
        s.setState(rs.getString("State"));
        s.setDeposit(rs.getDouble("Deposit"));
        s.setNote(rs.getString("Note"));
        s.setCid(rs.getString("Cid"));
        s.setRid(rs.getString("Rid"));
        s.setCname(rs.getString("Cname"));
        s.setRstate(rs.getString("RState"));
        return s;
    }
}
