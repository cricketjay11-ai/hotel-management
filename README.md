# 宾馆住宿管理系统

> JavaFX 桌面应用 · JDK 21 · MySQL 8.0 · Druid 连接池 · Apache POI

---

## 一、运行环境

| 组件 | 版本要求 | 下载地址 |
|---|---|---|
| JDK | **21** | https://jdk.java.net/21/ |
| JavaFX SDK | **21.0.5** | https://gluonhq.com/products/javafx/ |
| MySQL | **8.0+** | https://dev.mysql.com/downloads/mysql/ |

> ⚠️ JDK 版本必须 ≥ 21，低版本无法运行。

---

## 二、快速开始

### 第 1 步：导入数据库

打开 MySQL 命令行或 Navicat，执行项目根目录下的 SQL 脚本：

```sql
source hotel_db.sql;
```

或者用 MySQL 客户端直接导入 `hotel_db.sql`。

脚本会自动创建数据库 `wangan202407074220`，包含 6 张表、2 个视图、1 个存储过程、1 个触发器，以及初始测试数据。

### 第 2 步：配置数据库连接

打开 `src/hotel/dao/DBUtil.java`，确认数据库连接信息与你的环境一致：

```java
ds.setUrl("jdbc:mysql://localhost:3306/wangan202407074220?...");
ds.setUsername("root");       // ← 改成你的 MySQL 用户名
ds.setPassword("123456");     // ← 改成你的 MySQL 密码
```

### 第 3 步：配置 JDK 和 JavaFX 路径

打开 `build.bat` 和 `run.bat`，**修改最上面的两行**：

```bat
set JAVA_HOME=C:\Program Files\Microsoft\jdk-21.0.11.10-hotspot   ← 改成你的 JDK 路径
set FX_PATH=d:\javafx\javafx-sdk-21.0.5\lib                        ← 改成你的 JavaFX lib 路径
```

### 第 4 步：编译

双击运行（或在命令行执行）：

```bat
build.bat
```

看到 `编译成功！` 即表示编译通过。

### 第 5 步：启动

```bat
run.bat
```

---

## 三、系统默认账号

| 角色 | 用户名 | 密码 |
|---|---|---|
| 管理员 | admin | admin123 |
| 前台 | front | front123 |
| 经理 | manager | manager123 |

> 不同角色看到的菜单不同：管理员有"用户管理"选项卡，前台和经理没有。

---

## 四、项目结构

```
hotel-management/
├── build.bat              # 编译脚本
├── run.bat                # 启动脚本
├── hotel_db.sql           # 数据库建表 + 初始数据
├── README.md              # 本文件
├── lib/                   # 依赖 JAR 包（11 个）
│   ├── mysql-connector-j-8.0.33.jar
│   ├── druid-1.2.20.jar
│   ├── poi-5.2.5.jar
│   ├── poi-ooxml-5.2.5.jar
│   ├── poi-ooxml-lite-5.2.5.jar
│   ├── xmlbeans-5.1.1.jar
│   ├── commons-collections4-4.4.jar
│   ├── commons-compress-1.26.1.jar
│   ├── commons-io-2.15.1.jar
│   ├── log4j-api-2.22.1.jar
│   └── log4j-core-2.22.1.jar
└── src/
    └── hotel/
        ├── Main.java              # 程序入口
        ├── entity/                # 实体类（6 个）
        │   ├── RType.java         # 房型
        │   ├── Room.java          # 房间
        │   ├── Guest.java         # 客人
        │   ├── Stay.java          # 住宿记录
        │   ├── Bill.java          # 账单
        │   └── Users.java         # 系统用户
        ├── dao/                   # 数据访问层（7 个）
        │   ├── DBUtil.java        # Druid 连接池工具
        │   ├── RTypeDAO.java
        │   ├── RoomDAO.java
        │   ├── GuestDAO.java
        │   ├── StayDAO.java
        │   ├── BillDAO.java
        │   └── UsersDAO.java
        ├── service/               # 业务逻辑层
        │   └── HotelService.java  # 入住/退房/修改入住（含事务）
        └── ui/                    # 界面层（6 个）
            ├── LoginDialog.java   # 登录窗口
            ├── MainFrame.java     # 主框架（选项卡容器）
            ├── RoomPanel.java     # 客房管理
            ├── GuestPanel.java    # 客人管理
            ├── StayPanel.java     # 住宿管理
            ├── BillPanel.java     # 账单与报表
            └── UserPanel.java     # 用户管理（仅管理员可见）
```

---

## 五、技术亮点

| 加分项 | 说明 | 位置 |
|---|---|---|
| 连接池 | Alibaba Druid，初始 3 连接，最大 10 | [DBUtil.java](src/hotel/dao/DBUtil.java) |
| 事务处理 | 入住/退房/修改入住，多表操作失败自动回滚 | [HotelService.java](src/hotel/service/HotelService.java) |
| 分页查询 | 全部列表页每页 8 条，LIMIT/OFFSET 实现 | 各 DAO 的 `findByPage()` |
| Stream API | 过滤空闲房间、按状态分组统计、房型名映射 | [RoomDAO.java](src/hotel/dao/RoomDAO.java) 等 |
| Excel 导出 | Apache POI，一键导出账单报表（.xlsx） | [BillPanel.java](src/hotel/ui/BillPanel.java) |

---

## 六、常见问题

**Q: 编译时提示 "javac: 找不到文件"**
> 确认 `JAVA_HOME` 路径正确，且 `%JAVA_HOME%\bin` 下有 `javac.exe`。

**Q: 启动时报 "缺少 JavaFX 运行时组件"**
> 确认 `FX_PATH` 指向 JavaFX SDK 的 `lib` 目录，且该目录下有 `javafx.controls.jar` 等文件。

**Q: 登录时报 "Communications link failure"**
> MySQL 服务未启动，或 `DBUtil.java` 中连接信息（端口、用户名、密码）不正确。

**Q: 中文乱码**
> `build.bat` 和 `run.bat` 已通过 `chcp 65001` 设置 UTF-8 编码。JDBC 连接 URL 中已指定 `serverTimezone=Asia/Shanghai`。
