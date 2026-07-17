package hotel.dao;
import hotel.entity.Bill;
import java.sql.*;
import java.util.*;

public class BillDAO {

    // 分页查询
    public List<Bill> findByPage(int page, int size) {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT * FROM Bill ORDER BY Bid DESC LIMIT ? OFFSET ?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, size);
            ps.setInt(2, (page - 1) * size);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public int count() {
        String sql = "SELECT COUNT(*) FROM Bill";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Bill> findByStay(int sid) {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT * FROM Bill WHERE Sid=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sid);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(Bill b) {
        String sql = "INSERT INTO Bill (Btype, Amount, Paid, Sid) VALUES (?,?,?,?)";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getBtype());
            ps.setDouble(2, b.getAmount());
            ps.setInt(3, b.getPaid());
            ps.setInt(4, b.getSid());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // 结清某次住宿的所有未结清账单，返回结清笔数
    public int settleByStay(int sid) {
        String sql = "UPDATE Bill SET Paid=1 WHERE Sid=? AND Paid=0";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sid);
            return ps.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // 收入统计：按费用类型汇总
    public Map<String, Double> revenueByType() {
        Map<String, Double> map = new LinkedHashMap<>();
        String sql = "SELECT Btype, SUM(Amount) AS Total FROM Bill WHERE Paid=1 GROUP BY Btype";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("Btype"), rs.getDouble("Total"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return map;
    }

    // 总收入
    public double totalRevenue() {
        String sql = "SELECT SUM(Amount) FROM Bill WHERE Paid=1";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // 当天已结清收入
    public double todayRevenue() {
        String sql = "SELECT SUM(Amount) FROM Bill WHERE Paid=1 AND DATE(Btime)=CURDATE()";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) { double v = rs.getDouble(1); return rs.wasNull() ? 0 : v; }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // 全部账单（导出用，已结清+未结清）
    public List<Bill> findAll() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT * FROM Bill ORDER BY Btime DESC";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    // 报表数据：全部已结清账单（导出 Excel 用）
    public List<Bill> findAllPaid() {
        List<Bill> list = new ArrayList<>();
        String sql = "SELECT * FROM Bill WHERE Paid=1 ORDER BY Btime DESC";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Bill mapRow(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setBid(rs.getInt("Bid"));
        b.setBtype(rs.getString("Btype"));
        b.setAmount(rs.getDouble("Amount"));
        Timestamp ts = rs.getTimestamp("Btime");
        if (ts != null) b.setBtime(ts.toLocalDateTime());
        b.setPaid(rs.getInt("Paid"));
        b.setSid(rs.getInt("Sid"));
        return b;
    }
}
