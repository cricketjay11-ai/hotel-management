package hotel.dao;

import hotel.entity.Guest;
import java.sql.*;
import java.util.*;

public class GuestDAO {

    // 分页查询（加分项：分页）
    public List<Guest> findByPage(int page, int size) {
        List<Guest> list = new ArrayList<>();
        String sql = "SELECT * FROM Guest LIMIT ? OFFSET ?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, size);
            ps.setInt(2, (page - 1) * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Guest g = new Guest();
                    g.setCid(rs.getString("Cid"));
                    g.setCname(rs.getString("Cname"));
                    g.setGender(rs.getString("Gender"));
                    g.setPhone(rs.getString("Phone"));
                    list.add(g);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM Guest";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Guest> findAll() {
        List<Guest> list = new ArrayList<>();
        String sql = "SELECT * FROM Guest";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Guest g = new Guest();
                g.setCid(rs.getString("Cid"));
                g.setCname(rs.getString("Cname"));
                g.setGender(rs.getString("Gender"));
                g.setPhone(rs.getString("Phone"));
                list.add(g);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Guest findById(String cid) {
        String sql = "SELECT * FROM Guest WHERE Cid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Guest g = new Guest();
                    g.setCid(rs.getString("Cid"));
                    g.setCname(rs.getString("Cname"));
                    g.setGender(rs.getString("Gender"));
                    g.setPhone(rs.getString("Phone"));
                    return g;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public List<Guest> search(String keyword) {
        List<Guest> list = new ArrayList<>();
        String sql = "SELECT * FROM Guest WHERE Cname LIKE ? OR Cid LIKE ? OR Phone LIKE ?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String kw = "%" + keyword + "%";
            ps.setString(1, kw);
            ps.setString(2, kw);
            ps.setString(3, kw);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Guest g = new Guest();
                    g.setCid(rs.getString("Cid"));
                    g.setCname(rs.getString("Cname"));
                    g.setGender(rs.getString("Gender"));
                    g.setPhone(rs.getString("Phone"));
                    list.add(g);
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Guest g) {
        String sql = "INSERT INTO Guest (Cid, Cname, Gender, Phone) VALUES (?,?,?,?)";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, g.getCid());
            ps.setString(2, g.getCname());
            ps.setString(3, g.getGender());
            ps.setString(4, g.getPhone());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean update(Guest g) {
        String sql = "UPDATE Guest SET Cname=?, Gender=?, Phone=? WHERE Cid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, g.getCname());
            ps.setString(2, g.getGender());
            ps.setString(3, g.getPhone());
            ps.setString(4, g.getCid());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(String cid) {
        String sql = "DELETE FROM Guest WHERE Cid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}
