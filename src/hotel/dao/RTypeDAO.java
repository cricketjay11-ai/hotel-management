package hotel.dao;

import hotel.entity.RType;
import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class RTypeDAO {

    public List<RType> findAll() {
        List<RType> list = new ArrayList<>();
        String sql = "SELECT * FROM RType";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                RType r = new RType();
                r.setTid(rs.getInt("Tid"));
                r.setTname(rs.getString("Tname"));
                r.setPrice(rs.getDouble("Price"));
                r.setCap(rs.getInt("Cap"));
                r.setDesp(rs.getString("Desp"));
                list.add(r);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public RType findById(int tid) {
        String sql = "SELECT * FROM RType WHERE Tid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tid);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    RType r = new RType();
                    r.setTid(rs.getInt("Tid"));
                    r.setTname(rs.getString("Tname"));
                    r.setPrice(rs.getDouble("Price"));
                    r.setCap(rs.getInt("Cap"));
                    r.setDesp(rs.getString("Desp"));
                    return r;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public int insert(RType r) {
        String sql = "INSERT INTO RType (Tname, Price, Cap, Desp) VALUES (?,?,?,?)";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getTname());
            ps.setDouble(2, r.getPrice());
            ps.setInt(3, r.getCap());
            ps.setString(4, r.getDesp());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return -1;
    }

    public boolean update(RType r) {
        String sql = "UPDATE RType SET Tname=?, Price=?, Cap=?, Desp=? WHERE Tid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, r.getTname());
            ps.setDouble(2, r.getPrice());
            ps.setInt(3, r.getCap());
            ps.setString(4, r.getDesp());
            ps.setInt(5, r.getTid());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public boolean delete(int tid) {
        String sql = "DELETE FROM RType WHERE Tid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, tid);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Stream：房型名列表
    public List<String> getTypeNames() {
        return findAll().stream().map(RType::getTname).collect(Collectors.toList());
    }
}
