-- ============================================================
-- 宾馆住宿管理系统 — 数据库设计
-- DBMS: MySQL 8.0+
-- ============================================================

-- ----------------------------
-- 一、创建数据库
-- ----------------------------
DROP DATABASE IF EXISTS wangan202407074220;
CREATE DATABASE wangan202407074220 CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE wangan202407074220;

-- ----------------------------
-- 二、创建表
-- ----------------------------

-- 1. 房型表
CREATE TABLE RType (
    Tid     INT AUTO_INCREMENT,
    Tname   VARCHAR(20)   NOT NULL,
    Price   DECIMAL(10,2) NOT NULL CHECK (Price > 0),
    Cap     INT           DEFAULT 2,
    Desp    VARCHAR(200),
    PRIMARY KEY (Tid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 客房表
CREATE TABLE Room (
    Rid    VARCHAR(10),
    Floor  INT         NOT NULL,
    State  VARCHAR(10) DEFAULT '空闲',
    Note   VARCHAR(200),
    Tid    INT         NOT NULL,
    PRIMARY KEY (Rid),
    CONSTRAINT chk_RoomState CHECK (State IN ('空闲','已住','打扫中','维修')),
    CONSTRAINT fk_Room_RType FOREIGN KEY (Tid) REFERENCES RType(Tid)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 客人表
CREATE TABLE Guest (
    Cid    VARCHAR(18),
    Cname  VARCHAR(20) NOT NULL,
    Gender VARCHAR(2),
    Phone  VARCHAR(15),
    PRIMARY KEY (Cid),
    CONSTRAINT chk_Gender CHECK (Gender IN ('男','女'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 住宿记录表（核心表）
CREATE TABLE Stay (
    Sid     INT AUTO_INCREMENT,
    Cin     DATETIME     NOT NULL,
    CoutPre DATETIME     NOT NULL,
    CoutAct DATETIME,
    State   VARCHAR(10)  DEFAULT '已预订',
    Deposit DECIMAL(10,2) DEFAULT 0.00,
    Note    VARCHAR(200),
    Cid     VARCHAR(18)  NOT NULL,
    Rid     VARCHAR(10)  NOT NULL,
    PRIMARY KEY (Sid),
    CONSTRAINT chk_StayState CHECK (State IN ('已预订','已入住','已退房','已取消')),
    CONSTRAINT chk_Deposit   CHECK (Deposit >= 0),
    CONSTRAINT chk_CoutTime  CHECK (CoutAct IS NULL OR CoutAct >= Cin),
    CONSTRAINT fk_Stay_Guest FOREIGN KEY (Cid) REFERENCES Guest(Cid)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_Stay_Room  FOREIGN KEY (Rid) REFERENCES Room(Rid)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 账单表
CREATE TABLE Bill (
    Bid    INT AUTO_INCREMENT,
    Btype  VARCHAR(20)  NOT NULL,
    Amount DECIMAL(10,2) NOT NULL,
    Btime  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    Paid   TINYINT(1)   DEFAULT 0,
    Sid    INT          NOT NULL,
    PRIMARY KEY (Bid),
    CONSTRAINT chk_Btype  CHECK (Btype IN ('房费','赔偿','其他')),
    CONSTRAINT chk_Amount CHECK (Amount >= 0),
    CONSTRAINT fk_Bill_Stay FOREIGN KEY (Sid) REFERENCES Stay(Sid)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 系统用户表
CREATE TABLE Users (
    Uid   INT AUTO_INCREMENT,
    Uname VARCHAR(20) NOT NULL,
    Upwd  VARCHAR(50) NOT NULL,
    Role  VARCHAR(10) NOT NULL,
    PRIMARY KEY (Uid),
    CONSTRAINT chk_Role    CHECK (Role IN ('前台','经理','管理员')),
    CONSTRAINT uk_Uname    UNIQUE (Uname)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


-- ----------------------------
-- 三、索引设计（物理设计）
-- ----------------------------

-- 按房间状态查询空闲房间
CREATE INDEX idx_Room_State ON Room(State);

-- 按住宿状态查询在住/预订记录
CREATE INDEX idx_Stay_State ON Stay(State);

-- 按入住时间范围查询
CREATE INDEX idx_Stay_Cin ON Stay(Cin);

-- 按客人身份证查询历史住宿
CREATE INDEX idx_Stay_Cid ON Stay(Cid);


-- ----------------------------
-- 四、创建视图
-- ----------------------------

-- 视图1：当前可用房间
CREATE VIEW v_FreeRoom AS
SELECT r.Rid, r.Floor, t.Tname, t.Price, t.Cap
FROM Room r
JOIN RType t ON r.Tid = t.Tid
WHERE r.State = '空闲';

-- 视图2：当前在住客人
CREATE VIEW v_InGuest AS
SELECT g.Cid, g.Cname, g.Gender, g.Phone,
       s.Rid, s.Cin, s.CoutPre
FROM Guest g
JOIN Stay s ON g.Cid = s.Cid
WHERE s.State = '已入住';


-- ----------------------------
-- 五、存储过程：办理入住
-- ----------------------------
-- 校验房间状态 → 插入住宿记录 → 更新房间状态（事务）

DELIMITER $$

CREATE PROCEDURE sp_CheckIn(
    IN p_Cid     VARCHAR(18),
    IN p_Rid     VARCHAR(10),
    IN p_CoutPre DATETIME,
    IN p_Deposit DECIMAL(10,2)
)
BEGIN
    DECLARE r_state VARCHAR(10);

    START TRANSACTION;

    -- 查询并锁定房间状态
    SELECT State INTO r_state FROM Room WHERE Rid = p_Rid FOR UPDATE;

    -- 校验
    IF r_state IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '错误：房间号不存在';
    ELSEIF r_state != '空闲' THEN
        SIGNAL SQLSTATE '45001' SET MESSAGE_TEXT = '错误：该房间当前不可用';
    END IF;

    -- 插入住宿记录
    INSERT INTO Stay (Cin, CoutPre, State, Deposit, Cid, Rid)
    VALUES (NOW(), p_CoutPre, '已入住', p_Deposit, p_Cid, p_Rid);

    -- 更新房间状态
    UPDATE Room SET State = '已住' WHERE Rid = p_Rid;

    COMMIT;
    SELECT CONCAT('入住成功！房间号：', p_Rid, '，客人身份证：', p_Cid) AS Msg;
END$$

DELIMITER ;


-- ----------------------------
-- 六、触发器：退房自动更新房间状态
-- ----------------------------

DELIMITER $$

CREATE TRIGGER trg_CheckOut
AFTER UPDATE ON Stay
FOR EACH ROW
BEGIN
    IF NEW.State = '已退房' AND OLD.State != '已退房' THEN
        UPDATE Room SET State = '打扫中' WHERE Rid = NEW.Rid;
    END IF;
END$$

DELIMITER ;


-- ----------------------------
-- 七、创建用户并授权
-- ----------------------------

-- 管理员（全部权限）
DROP USER IF EXISTS 'admin'@'localhost';
CREATE USER 'admin'@'localhost' IDENTIFIED BY 'Admin@123';
GRANT ALL PRIVILEGES ON wangan202407074220.* TO 'admin'@'localhost';

-- 前台（业务表读写，不能改房型价格）
DROP USER IF EXISTS 'front'@'localhost';
CREATE USER 'front'@'localhost' IDENTIFIED BY 'Front@123';
GRANT SELECT, INSERT, UPDATE ON wangan202407074220.Guest TO 'front'@'localhost';
GRANT SELECT, INSERT, UPDATE ON wangan202407074220.Stay  TO 'front'@'localhost';
GRANT SELECT, INSERT, UPDATE ON wangan202407074220.Bill  TO 'front'@'localhost';
GRANT SELECT, UPDATE         ON wangan202407074220.Room  TO 'front'@'localhost';
GRANT SELECT                 ON wangan202407074220.RType TO 'front'@'localhost';

-- 经理（可查看全部、调价，不能管用户）
DROP USER IF EXISTS 'manager'@'localhost';
CREATE USER 'manager'@'localhost' IDENTIFIED BY 'Manager@123';
GRANT SELECT                 ON wangan202407074220.*     TO 'manager'@'localhost';
GRANT UPDATE                 ON wangan202407074220.RType TO 'manager'@'localhost';
GRANT SELECT, INSERT, UPDATE ON wangan202407074220.Bill  TO 'manager'@'localhost';

FLUSH PRIVILEGES;


-- ----------------------------
-- 八、插入测试数据
-- ----------------------------

-- 房型
INSERT INTO RType (Tname, Price, Cap, Desp) VALUES
('标准单人间', 188.00, 1, '一张单人床'),
('标准双人间', 268.00, 2, '两张单人床或一张双人床'),
('豪华大床房', 388.00, 2, '一张大床，独立会客区'),
('商务套房',  588.00, 2, '一室一厅，办公设施'),
('家庭套房',  688.00, 4, '两室一厅，适合家庭');

-- 客房
INSERT INTO Room (Rid, Floor, State, Tid) VALUES
('101',1,'空闲',1), ('102',1,'空闲',1), ('103',1,'已住',1),
('201',2,'空闲',2), ('202',2,'打扫中',2), ('203',2,'空闲',2),
('301',3,'空闲',3), ('302',3,'已住',3), ('303',3,'维修',3),
('401',4,'空闲',4), ('402',4,'空闲',4), ('403',4,'已住',4),
('501',5,'空闲',5), ('502',5,'空闲',5), ('503',5,'空闲',5);

-- 客人
INSERT INTO Guest (Cid, Cname, Gender, Phone) VALUES
('110101199001011234', '张三', '男', '13800001111'),
('110101199205052345', '李四', '女', '13900002222'),
('110101198812123456', '王五', '男', '13600003333');

-- 住宿记录
INSERT INTO Stay (Cin, CoutPre, CoutAct, State, Deposit, Cid, Rid) VALUES
('2026-07-01 14:00:00','2026-07-03 12:00:00','2026-07-03 11:30:00',
 '已退房',400.00,'110101199001011234','101'),
('2026-07-02 20:00:00','2026-07-04 12:00:00',NULL,
 '已入住',500.00,'110101199205052345','103'),
('2026-07-03 09:00:00','2026-07-05 12:00:00',NULL,
 '已入住',600.00,'110101198812123456','302');

-- 账单
INSERT INTO Bill (Btype, Amount, Paid, Sid) VALUES
('房费',536.00,1,1),
('房费',536.00,0,2),
('其他', 30.00,0,2),
('房费',776.00,0,3);

-- 系统用户
INSERT INTO Users (Uname, Upwd, Role) VALUES
('admin',   'admin123',  '管理员'),
('front',   'front123',  '前台'),
('manager', 'manager123','经理');


-- ============================================================
-- 测试语句（可选执行）
-- ============================================================
-- 查看可用房间
-- SELECT * FROM v_FreeRoom;

-- 查看在住客人
-- SELECT * FROM v_InGuest;

-- 办理入住
-- CALL sp_CheckIn('110101199001011234','201','2026-07-05 12:00:00',400.00);

-- 办理退房（触发器自动将房间改为"打扫中"）
-- UPDATE Stay SET State='已退房', CoutAct=NOW() WHERE Sid=2;
-- SELECT * FROM Room WHERE Rid='103';  -- State 应变为"打扫中"
