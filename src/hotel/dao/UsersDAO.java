package hotel.dao;

import hotel.entity.Users;
import java.sql.*;

public class UsersDAO {

    public Users login(String uname, String upwd) {
        String sql = "SELECT * FROM Users WHERE Uname=? AND Upwd=?";
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, uname);
            ps.setString(2, upwd);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Users u = new Users();
                    u.setUid(rs.getInt("Uid"));
                    u.setUname(rs.getString("Uname"));
                    u.setUpwd(rs.getString("Upwd"));
                    u.setRole(rs.getString("Role"));
                    return u;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}
