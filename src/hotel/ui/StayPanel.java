package hotel.ui;

import hotel.dao.*;
import hotel.entity.*;
import hotel.service.HotelService;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StayPanel {
    private StayDAO dao = new StayDAO();
    private RoomDAO roomDAO = new RoomDAO();
    private BillDAO billDAO = new BillDAO();
    private HotelService service = new HotelService();
    private TableView<Stay> table = new TableView<>();
    private int page = 1, size = 8, total;
    private Label lblPage = new Label();
    private VBox pane;

    public StayPanel() {
        pane = new VBox(10);
        pane.setPadding(new Insets(10));
        initTable();
        pane.getChildren().addAll(createToolbar(), table, createPager());
        refresh();
    }

    private void initTable() {
        String[] cols = {"编号","客人","身份证号","房间","入住时间","预计退房","实际退房","状态","押金"};
        String[] props = {"sid","cname","cid","rid","cin","coutPre","coutAct","state","deposit"};
        for (int i = 0; i < cols.length; i++) {
            TableColumn<Stay, String> c = new TableColumn<>(cols[i]);
            c.setCellValueFactory(new PropertyValueFactory<>(props[i]));
            table.getColumns().add(c);
        }
        table.setPrefHeight(400);

        // 状态着色
        for (TableColumn<Stay, ?> c : table.getColumns()) {
            if ("状态".equals(c.getText())) {
                ((TableColumn<Stay, String>) c).setCellFactory(col -> new TableCell<>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) { setText(""); setStyle(""); return; }
                        setText(item);
                        switch (item) {
                            case "已入住" -> setStyle("-fx-text-fill:green; -fx-font-weight:bold;");
                            case "已退房" -> setStyle("-fx-text-fill:gray;");
                            case "已预订" -> setStyle("-fx-text-fill:blue;");
                            case "已取消" -> setStyle("-fx-text-fill:red;");
                        }
                    }
                });
                break;
            }
        }
    }

    private HBox createToolbar() {
        HBox bar = new HBox(10);
        Button btnCheckIn = new Button("办理入住");
        Button btnCheckOut = new Button("办理退房");
        Button btnRefresh = new Button("刷新");

        btnCheckIn.setOnAction(e -> showCheckInDialog());
        btnCheckOut.setOnAction(e -> {
            Stay s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                String result = service.checkOut(s.getSid());
                showAlert(result);
                refresh();
            }
        });
        Button btnCharge = new Button("添加费用");
        btnCharge.setOnAction(e -> {
            Stay s = table.getSelectionModel().getSelectedItem();
            if (s != null) showChargeDialog(s.getSid());
        });
        Button btnModify = new Button("修改入住");
        btnModify.setOnAction(e -> {
            Stay s = table.getSelectionModel().getSelectedItem();
            if (s != null) showModifyDialog(s);
        });
        btnRefresh.setOnAction(e -> refresh());

        bar.getChildren().addAll(btnCheckIn, btnCheckOut, btnCharge, btnModify, btnRefresh);
        return bar;
    }

    private void showModifyDialog(Stay s) {
        if (!"已入住".equals(s.getState())) {
            showAlert("只有已入住的记录才能修改！");
            return;
        }

        Stage dlg = new Stage();
        dlg.setTitle("修改入住 - 编号：" + s.getSid());
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));

        // 当前已住天数
        long currentDays = java.time.temporal.ChronoUnit.DAYS.between(s.getCin(), s.getCoutPre());
        if (currentDays <= 0) currentDays = 1;

        // 房间选择（空闲房间 + 当前房间）
        ComboBox<String> cbRoom = new ComboBox<>();
        roomDAO.findFree().stream().map(Room::getRid).forEach(cbRoom.getItems()::add);
        if (!cbRoom.getItems().contains(s.getRid())) {
            cbRoom.getItems().add(0, s.getRid());
        }
        cbRoom.setValue(s.getRid());

        // 修改入住天数
        TextField tfDays = new TextField(String.valueOf(currentDays));
        tfDays.setPromptText("入住总天数");

        grid.addRow(0, new Label("当前房间："), new Label(s.getRid()));
        grid.addRow(1, new Label("更换房间："), cbRoom);
        grid.addRow(2, new Label("入住天数："), tfDays);

        Label lblHint = new Label("修改后预计退房将根据入住时间 + 天数重新计算");
        lblHint.setStyle("-fx-text-fill:gray; -fx-font-size:11px;");
        grid.add(lblHint, 0, 3, 2, 1);

        Button btnSave = new Button("确认修改");
        btnSave.setOnAction(e -> {
            try {
                String newRid = cbRoom.getValue();
                int totalDays = Integer.parseInt(tfDays.getText().trim());
                if (totalDays <= 0) { showAlert("入住天数必须为正整数！"); return; }
                if (newRid == null || newRid.isEmpty()) { showAlert("请选择房间！"); return; }

                String result = service.modifyStay(s.getSid(), newRid, totalDays);
                showAlert(result);
                dlg.close();
                refresh();
            } catch (NumberFormatException ex) {
                showAlert("请输入正确的天数！");
            }
        });
        grid.add(btnSave, 1, 4);

        dlg.setScene(new Scene(grid, 420, 240));
        dlg.show();
    }

    private void showChargeDialog(int sid) {
        Stage dlg = new Stage();
        dlg.setTitle("添加费用 - 住宿编号：" + sid);
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));

        ComboBox<String> cbType = new ComboBox<>();
        cbType.getItems().addAll("赔偿", "其他");
        cbType.setValue("赔偿");
        TextField tfAmount = new TextField();
        tfAmount.setPromptText("金额");
        TextField tfNote = new TextField();
        tfNote.setPromptText("备注（如：打碎水杯）");

        grid.addRow(0, new Label("费用类型："), cbType);
        grid.addRow(1, new Label("金额："), tfAmount);
        grid.addRow(2, new Label("备注："), tfNote);

        Button btnSave = new Button("确认添加");
        btnSave.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(tfAmount.getText().trim());
                Bill b = new Bill();
                b.setBtype(cbType.getValue());
                b.setAmount(amount);
                b.setPaid(0);
                b.setSid(sid);
                if (billDAO.insert(b)) {
                    showAlert("费用添加成功！¥" + amount);
                    dlg.close();
                    refresh();
                }
            } catch (NumberFormatException ex) {
                showAlert("请输入正确的金额！");
            }
        });
        grid.add(btnSave, 1, 3);

        dlg.setScene(new Scene(grid, 350, 220));
        dlg.show();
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

    private void showCheckInDialog() {
        Stage dlg = new Stage();
        dlg.setTitle("办理入住");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));

        TextField tfCid = new TextField();
        tfCid.setPromptText("客人身份证号");
        ComboBox<String> cbRoom = new ComboBox<>();
        // Stream: 获取空闲房间号列表
        roomDAO.findFree().stream().map(Room::getRid).forEach(cbRoom.getItems()::add);
        if (!cbRoom.getItems().isEmpty()) cbRoom.setValue(cbRoom.getItems().get(0));

        TextField tfDays = new TextField("1");
        TextField tfDeposit = new TextField("400");

        grid.addRow(0, new Label("身份证号："), tfCid);
        grid.addRow(1, new Label("房间："), cbRoom);
        grid.addRow(2, new Label("预住天数："), tfDays);
        grid.addRow(3, new Label("押金："), tfDeposit);

        Button btnSave = new Button("确认入住");
        btnSave.setOnAction(e -> {
            try {
                String cid = tfCid.getText().trim();
                String rid = cbRoom.getValue();
                int days = Integer.parseInt(tfDays.getText().trim());
                double deposit = Double.parseDouble(tfDeposit.getText().trim());
                LocalDateTime coutPre = LocalDateTime.now().plusDays(days);
                String result = service.checkIn(cid, rid, coutPre, deposit);
                showAlert(result);
                dlg.close();
                refresh();
            } catch (NumberFormatException ex) {
                showAlert("请输入正确的天数和押金金额！");
            }
        });
        grid.add(btnSave, 1, 4);

        dlg.setScene(new Scene(grid, 400, 250));
        dlg.show();
    }

    private void refresh() {
        total = dao.count();
        table.getItems().clear();
        table.getItems().addAll(dao.findByPage(page, size));
        int maxPage = (int) Math.ceil((double) total / size);
        lblPage.setText("第 " + page + "/" + maxPage + " 页，共 " + total + " 条");
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public VBox getPane() { return pane; }
}
