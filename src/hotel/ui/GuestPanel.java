package hotel.ui;

import hotel.dao.GuestDAO;
import hotel.entity.Guest;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class GuestPanel {
    private GuestDAO dao = new GuestDAO();
    private TableView<Guest> table = new TableView<>();
    private TextField tfSearch = new TextField();
    private int page = 1, size = 8, total;
    private Label lblPage = new Label();
    private VBox pane;

    public GuestPanel() {
        pane = new VBox(10);
        pane.setPadding(new Insets(10));
        initTable();
        pane.getChildren().addAll(createToolbar(), table, createPager());
        refresh();
    }

    private void initTable() {
        TableColumn<Guest, String> c1 = new TableColumn<>("身份证号");
        c1.setCellValueFactory(new PropertyValueFactory<>("cid"));
        TableColumn<Guest, String> c2 = new TableColumn<>("姓名");
        c2.setCellValueFactory(new PropertyValueFactory<>("cname"));
        TableColumn<Guest, String> c3 = new TableColumn<>("性别");
        c3.setCellValueFactory(new PropertyValueFactory<>("gender"));
        TableColumn<Guest, String> c4 = new TableColumn<>("电话");
        c4.setCellValueFactory(new PropertyValueFactory<>("phone"));
        table.getColumns().addAll(c1, c2, c3, c4);
        table.setPrefHeight(400);
    }

    private HBox createToolbar() {
        HBox bar = new HBox(10);
        tfSearch.setPromptText("搜索姓名/身份证/电话...");
        Button btnSearch = new Button("搜索");
        Button btnAdd = new Button("添加客人");
        Button btnEdit = new Button("修改");
        Button btnDelete = new Button("删除");
        Button btnRefresh = new Button("全部");

        btnSearch.setOnAction(e -> search());
        btnRefresh.setOnAction(e -> refresh());
        btnAdd.setOnAction(e -> showEditDialog(null));
        btnEdit.setOnAction(e -> {
            Guest g = table.getSelectionModel().getSelectedItem();
            if (g != null) showEditDialog(g);
        });
        btnDelete.setOnAction(e -> {
            Guest g = table.getSelectionModel().getSelectedItem();
            if (g != null && dao.delete(g.getCid())) refresh();
        });

        bar.getChildren().addAll(tfSearch, btnSearch, btnRefresh, btnAdd, btnEdit, btnDelete);
        return bar;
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

    private void search() {
        String kw = tfSearch.getText().trim();
        if (kw.isEmpty()) { refresh(); return; }
        table.getItems().clear();
        table.getItems().addAll(dao.search(kw));
        lblPage.setText("搜索结果");
    }

    private void refresh() {
        total = dao.count();
        table.getItems().clear();
        table.getItems().addAll(dao.findByPage(page, size));
        int maxPage = (int) Math.ceil((double) total / size);
        lblPage.setText("第 " + page + "/" + maxPage + " 页，共 " + total + " 人");
    }

    public VBox getPane() { return pane; }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showEditDialog(Guest old) {
        Stage dlg = new Stage();
        dlg.setTitle(old == null ? "添加客人" : "修改客人信息");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));

        TextField tfCid = new TextField(old != null ? old.getCid() : "");
        TextField tfName = new TextField(old != null ? old.getCname() : "");
        ComboBox<String> cbGender = new ComboBox<>(FXCollections.observableArrayList("男", "女"));
        if (old != null) cbGender.setValue(old.getGender());
        else cbGender.setValue("男");
        TextField tfPhone = new TextField(old != null ? old.getPhone() : "");

        grid.addRow(0, new Label("身份证号："), tfCid);
        grid.addRow(1, new Label("姓名："), tfName);
        grid.addRow(2, new Label("性别："), cbGender);
        grid.addRow(3, new Label("电话："), tfPhone);

        Button btnSave = new Button("保存");
        btnSave.setOnAction(e -> {
            Guest g = new Guest(tfCid.getText().trim(), tfName.getText().trim(),
                    cbGender.getValue(), tfPhone.getText().trim());
            boolean ok = (old == null) ? dao.insert(g) : dao.update(g);
            if (ok) { dlg.close(); refresh(); }
            else {
                showAlert(old == null ? "身份证号 " + tfCid.getText().trim() + " 已存在，请勿重复添加！" : "修改失败，请检查输入！");
            }
        });
        grid.add(btnSave, 1, 4);

        dlg.setScene(new Scene(grid, 350, 250));
        dlg.show();
    }
}
