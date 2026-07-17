package hotel.service;

import hotel.dao.*;
import hotel.entity.*;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * 业务逻辑层（加分项：事务处理）
 */
public class HotelService {
    private RoomDAO roomDAO = new RoomDAO();
    private StayDAO stayDAO = new StayDAO();
    private BillDAO billDAO = new BillDAO();
    private GuestDAO guestDAO = new GuestDAO();

    /**
     * 办理入住（事务：插入住宿记录 + 更新房间状态 + 生成房费账单）
     */
    public String checkIn(String cid, String rid, LocalDateTime coutPre, double deposit) {
        // 先确保客人存在，不存在则提示添加
        Guest g = guestDAO.findById(cid);
        if (g == null) return "客人不存在，请先登记客人信息！";

        Room r = roomDAO.findById(rid);
        if (r == null) return "房间号不存在！";
        if (!"空闲".equals(r.getState())) return "该房间当前不可用（状态：" + r.getState() + "）";

        Connection conn = null;
        try {
            conn = DBUtil.getConn();
            conn.setAutoCommit(false); // 开启事务

            // 1. 插入住宿记录
            Stay s = new Stay();
            s.setCin(LocalDateTime.now());
            s.setCoutPre(coutPre);
            s.setState("已入住");
            s.setDeposit(deposit);
            s.setCid(cid);
            s.setRid(rid);
            int sid = stayDAO.insert(s);

            // 2. 更新房间状态
            roomDAO.updateState(rid, "已住");

            // 3. 生成房费账单（预估）
            RType rt = new RTypeDAO().findById(r.getTid());
            if (rt != null) {
                Bill b = new Bill();
                b.setBtype("房费");
                b.setAmount(rt.getPrice()); // 暂记一天，退房时按实际天数算
                b.setPaid(0);
                b.setSid(sid);
                billDAO.insert(b);
            }

            conn.commit();
            return "入住成功！住宿编号：" + sid;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return "入住失败，已回滚：" + e.getMessage();
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } }
            catch (SQLException e) { e.printStackTrace(); }
        }
    }

    /**
     * 修改入住信息（事务：更换房间 + 调整天数 + 房间状态切换）
     */
    public String modifyStay(int sid, String newRid, int totalDays) {
        Stay s = stayDAO.findById(sid);
        if (s == null) return "住宿记录不存在！";
        if (!"已入住".equals(s.getState())) return "当前状态不是已入住，无法修改！";

        String oldRid = s.getRid();
        boolean changeRoom = !oldRid.equals(newRid);

        // 如果要换房，检查新房间是否可用
        if (changeRoom) {
            Room newRoom = roomDAO.findById(newRid);
            if (newRoom == null) return "目标房间号不存在！";
            if (!"空闲".equals(newRoom.getState()))
                return "目标房间 " + newRid + " 当前不可用（状态：" + newRoom.getState() + "）";
        }

        Connection conn = null;
        try {
            conn = DBUtil.getConn();
            conn.setAutoCommit(false);

            // 1. 计算新的预计退房时间
            LocalDateTime newCoutPre = s.getCin().plusDays(totalDays);

            // 2. 更新住宿记录
            stayDAO.updateStay(sid, newRid, newCoutPre);

            // 3. 房间状态切换
            if (changeRoom) {
                roomDAO.updateState(oldRid, "打扫中");
                roomDAO.updateState(newRid, "已住");
            }

            conn.commit();
            String msg = "修改成功！";
            if (changeRoom) msg += " 房间 " + oldRid + " → " + newRid;
            msg += "，入住 " + totalDays + " 天，预计退房 " + newCoutPre.toString().replace("T", " ");
            return msg;
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return "修改失败，已回滚：" + e.getMessage();
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } }
            catch (SQLException e) { e.printStackTrace(); }
        }
    }

    /**
     * 办理退房（事务：更新住宿记录 + 结清账单 + 更新房间状态）
     */
    public String checkOut(int sid) {
        Stay s = stayDAO.findById(sid);
        if (s == null) return "住宿记录不存在！";
        if (!"已入住".equals(s.getState())) return "当前状态不是已入住，无法退房！";

        Connection conn = null;
        try {
            conn = DBUtil.getConn();
            conn.setAutoCommit(false);

            // 1. 更新住宿记录（状态→已退房，记录实际退房时间）
            stayDAO.checkout(sid);

            // 2. 结清该住宿的所有未结清账单
            int settled = billDAO.settleByStay(sid);

            // 3. 将房间状态改为打扫中（触发器也会做，这里显式保证）
            roomDAO.updateState(s.getRid(), "打扫中");

            conn.commit();
            return "退房成功！房间 " + s.getRid() + " 已改为打扫中，结清 " + settled + " 笔账单。";
        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return "退房失败，已回滚：" + e.getMessage();
        } finally {
            try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } }
            catch (SQLException e) { e.printStackTrace(); }
        }
    }
}
