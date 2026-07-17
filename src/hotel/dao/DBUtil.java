package hotel.dao;

import com.alibaba.druid.pool.DruidDataSource;
import java.sql.*;

/**
 * Druid 数据库连接池工具类（加分项：连接池）
 */
public class DBUtil {
    private static DruidDataSource ds;

    static {
        ds = new DruidDataSource();
        ds.setUrl("jdbc:mysql://localhost:3306/wangan202407074220?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true");
        ds.setUsername("root");
        ds.setPassword("123456");
        ds.setInitialSize(3);
        ds.setMaxActive(10);
        ds.setMinIdle(2);
    }

    public static Connection getConn() throws SQLException {
        return ds.getConnection();
    }

    public static void close(Connection c, Statement s, ResultSet r) {
        try { if (r != null) r.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (s != null) s.close(); } catch (SQLException e) { e.printStackTrace(); }
        try { if (c != null) c.close(); } catch (SQLException e) { e.printStackTrace(); }
    }
}
