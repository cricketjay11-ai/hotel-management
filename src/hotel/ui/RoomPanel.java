package hotel.ui;

import hotel.dao.*;
import hotel.entity.*;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.List;
import java.util.Map;

public class RoomPanel {
    private RoomDAO dao = new RoomDAO();
    private RTypeDAO typeDAO = new RTypeDAO();
    private TableView<Room> table = new TableView<>();
    private int page = 1, size = 8, total;
    private Label lblPage = new Label();
    private Label lblStats = new Label();
    private VBox pane;

    public RoomPanel() {
        pane = new VBox(10);
        pane.setPadding(new Insets(10));
        initTable();
        HBox toolbar = createToolbar();
        HBox pager = createPager();
        pane.getChildren().addAll(toolbar, table, pager);
        refresh();
    }

    private void initTable() {
        TableColumn<Room, String> c1 = new TableColumn<>("房间号");
        c1.setCellValueFactory(new PropertyValueFactory<>("rid"));
        TableColumn<Room, Integer> c2 = new TableColumn<>("楼层");
        c2.setCellValueFactory(new PropertyValueFactory<>("floor"));
        TableColumn<Room, String> c3 = new TableColumn<>("房型");
        c3.setCellValueFactory(new PropertyValueFactory<>("tname"));
        TableColumn<Room, String> c4 = new TableColumn<>("状态");
        c4.setCellValueFactory(new PropertyValueFactory<>("state"));
        TableColumn<Room, String> c5 = new TableColumn<>("备注");
        c5.setCellValueFactory(new PropertyValueFactory<>("note"));
        table.getColumns().addAll(c1, c2, c3, c4, c5);
        table.setPrefHeight(400);

        // 状态着色
        c4.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(""); setStyle(""); return; }
                setText(item);
                switch (item) {
                    case "空闲" -> setStyle("-fx-text-fill:green; -fx-font-weight:bold;");
                    case "已住" -> setStyle("-fx-text-fill:red; -fx-font-weight:bold;");
                    case "打扫中" -> setStyle("-fx-text-fill:orange;");
                    case "维修" -> setStyle("-fx-text-fill:gray;");
                }
            }
        });
    }

    private HBox createToolbar() {
        HBox bar = new HBox(10);

        Button btnAdd = new Button("添加房间");
        btnAdd.setOnAction(e -> showAddDialog());

        Button btnRefresh = new Button("刷新");
        btnRefresh.setOnAction(e -> refresh());

        Button btnFree = new Button("只看空闲");
        btnFree.setOnAction(e -> {
            table.getItems().clear();
            table.getItems().addAll(dao.findFree());
            lblPage.setText("空闲房间");
        });

        Button btnSetState = new Button("设置状态");
        btnSetState.setOnAction(e -> {
            Room r = table.getSelectionModel().getSelectedItem();
            if (r == null) {
                showAlert("请先选中一间房间！");
                return;
            }
            showSetStateDialog(r);
        });

        bar.getChildren().addAll(btnAdd, btnRefresh, btnFree, btnSetState, lblStats);
        return bar;
    }

    // ==================== 添加房间对话框 ====================
    private void showAddDialog() {
        Stage dlg = new Stage();
        dlg.setTitle("添加房间");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        // 房间号
        TextField tfRid = new TextField();
        tfRid.setPromptText("例如：101、202");

        // 楼层
        TextField tfFloor = new TextField();
        tfFloor.setPromptText("例如：1");

        // 房型下拉框（含房费显示）
        ComboBox<RType> cbType = new ComboBox<>();
        cbType.setPromptText("请选择房型");
        List<RType> types = typeDAO.findAll();
        cbType.getItems().addAll(types);

        // 房费标签，随房型选择自动更新
        Label lblPrice = new Label("未选择");
        lblPrice.setStyle("-fx-text-fill:gray;");
        cbType.setOnAction(e -> {
            RType selected = cbType.getValue();
            if (selected != null) {
                lblPrice.setText("¥" + selected.getPrice() + " /天");
                lblPrice.setStyle("-fx-text-fill:#333; -fx-font-weight:bold;");
            } else {
                lblPrice.setText("未选择");
                lblPrice.setStyle("-fx-text-fill:gray;");
            }
        });

        // 备注
        TextField tfNote = new TextField();
        tfNote.setPromptText("备注（可选）");

        grid.addRow(0, new Label("房间号："), tfRid);
        grid.addRow(1, new Label("楼层："), tfFloor);
        grid.addRow(2, new Label("房型："), cbType);
        grid.addRow(3, new Label("房费："), lblPrice);
        grid.addRow(4, new Label("备注："), tfNote);

        Button btnSave = new Button("保存");
        btnSave.setOnAction(e -> {
            // 校验房间号
            String rid = tfRid.getText().trim();
            if (rid.isEmpty()) {
                showAlert("请输入房间号！");
                return;
            }
            // 检查房间号是否已存在
            if (dao.findById(rid) != null) {
                showAlert("房间号 " + rid + " 已存在，请使用其他房间号！");
                return;
            }
            // 校验楼层
            int floor;
            try {
                floor = Integer.parseInt(tfFloor.getText().trim());
                if (floor <= 0) {
                    showAlert("楼层必须为正整数！");
                    return;
                }
            } catch (NumberFormatException ex) {
                showAlert("请输入正确的楼层（数字）！");
                return;
            }
            // 校验房型
            RType selectedType = cbType.getValue();
            if (selectedType == null) {
                showAlert("请选择房型！");
                return;
            }

            Room room = new Room();
            room.setRid(rid);
            room.setFloor(floor);
            room.setState("空闲");        // 新房间默认空闲
            room.setNote(tfNote.getText().trim());
            room.setTid(selectedType.getTid());

            if (dao.insert(room)) {
                showAlert("房间 " + rid + " 添加成功！");
                dlg.close();
                refresh();
            } else {
                showAlert("添加失败，请检查数据库连接！");
            }
        });

        Button btnCancel = new Button("取消");
        btnCancel.setOnAction(e -> dlg.close());

        HBox btnBar = new HBox(10, btnSave, btnCancel);
        btnBar.setAlignment(Pos.CENTER);
        grid.add(btnBar, 0, 5, 2, 1);

        dlg.setScene(new Scene(grid, 380, 280));
        dlg.show();
    }

    // ==================== 设置房间状态对话框 ====================
    private void showSetStateDialog(Room room) {
        Stage dlg = new Stage();
        dlg.setTitle("设置房间状态 - " + room.getRid());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));

        Label lblInfo = new Label("当前状态：" + room.getState());
        lblInfo.setStyle("-fx-font-weight:bold;");

        ComboBox<String> cbState = new ComboBox<>();
        cbState.getItems().addAll("空闲", "已住", "打扫中", "维修");
        cbState.setValue(room.getState());

        grid.addRow(0, lblInfo);
        grid.addRow(1, new Label("新状态："), cbState);

        Button btnSave = new Button("保存");
        btnSave.setOnAction(e -> {
            String newState = cbState.getValue();
            if (newState == null || newState.equals(room.getState())) {
                showAlert("请选择与当前不同的状态！");
                return;
            }
            if (dao.updateState(room.getRid(), newState)) {
                showAlert("房间 " + room.getRid() + " 状态已改为\"" + newState + "\"。");
                dlg.close();
                refresh();
            } else {
                showAlert("状态更新失败！");
            }
        });

        Button btnCancel = new Button("取消");
        btnCancel.setOnAction(e -> dlg.close());

        HBox btnBar = new HBox(10, btnSave, btnCancel);
        btnBar.setAlignment(Pos.CENTER);
        grid.add(btnBar, 0, 2, 2, 1);

        dlg.setScene(new Scene(grid, 350, 180));
        dlg.show();
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private HBox createPager() {
        HBox bar = new HBox(10);
        Button btnPrev = new Button("上一页");
        Button btnNext = new Button("下一页");
        btnPrev.setOnAction(e -> { if (page > 1) { page--; refresh(); } });
        btnNext.setOnAction(e -> { if (page * size < total) { page++; refresh(); } });
        bar.getChildren().addAll(btnPrev, btnNext, lblPage);
        return bar;
    }

    private void refresh() {
        total = dao.count();
        table.getItems().clear();
        table.getItems().addAll(dao.findByPage(page, size));
        int maxPage = (int) Math.ceil((double) total / size);
        lblPage.setText("第 " + page + "/" + maxPage + " 页，共 " + total + " 间");

        // 同步更新统计标签
        Map<String, Long> stats = dao.countByState();
        lblStats.setText("空闲:" + stats.getOrDefault("空闲", 0L) +
                " 已住:" + stats.getOrDefault("已住", 0L) +
                " 打扫:" + stats.getOrDefault("打扫中", 0L) +
                " 维修:" + stats.getOrDefault("维修", 0L));
    }

    public VBox getPane() { return pane; }
}
