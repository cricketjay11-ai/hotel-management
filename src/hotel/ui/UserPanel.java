package hotel.ui;

import hotel.dao.DBUtil;
import hotel.entity.Users;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.*;

public class UserPanel {
    private TableView<Users> table = new TableView<>();
    private VBox pane;

    public UserPanel() {
        pane = new VBox(10);
        pane.setPadding(new Insets(10));
        initTable();
        pane.getChildren().addAll(createToolbar(), table);
        refresh();
    }

    private void initTable() {
        TableColumn<Users, Integer> c0 = new TableColumn<>("编号");
        c0.setCellValueFactory(new PropertyValueFactory<>("uid"));
        TableColumn<Users, String> c1 = new TableColumn<>("用户名");
        c1.setCellValueFactory(new PropertyValueFactory<>("uname"));
        TableColumn<Users, String> c2 = new TableColumn<>("角色");
        c2.setCellValueFactory(new PropertyValueFactory<>("role"));
        table.getColumns().addAll(c0, c1, c2);
        table.setPrefHeight(400);
    }

    private HBox createToolbar() {
        HBox bar = new HBox(10);
        Button btnAdd = new Button("添加用户");
        Button btnDelete = new Button("删除用户");
        Button btnReset = new Button("重置密码");
        Button btnRefresh = new Button("刷新");

        btnAdd.setOnAction(e -> showUserDialog(null));
        btnDelete.setOnAction(e -> {
            Users u = table.getSelectionModel().getSelectedItem();
            if (u != null) {
                deleteUser(u.getUid());
                refresh();
            }
        });
        btnReset.setOnAction(e -> {
            Users u = table.getSelectionModel().getSelectedItem();
            if (u != null) {
                resetPwd(u.getUid());
            }
        });
        btnRefresh.setOnAction(e -> refresh());

        bar.getChildren().addAll(btnAdd, btnDelete, btnReset, btnRefresh);
        return bar;
    }

    private void showUserDialog(Users old) {
        Stage dlg = new Stage();
        dlg.setTitle(old == null ? "添加用户" : "修改用户");
        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(10);
        grid.setPadding(new Insets(15));

        TextField tfName = new TextField();
        PasswordField tfPwd = new PasswordField();
        ComboBox<String> cbRole = new ComboBox<>();
        cbRole.getItems().addAll("前台", "经理", "管理员");
        cbRole.setValue("前台");

        grid.addRow(0, new Label("用户名："), tfName);
        grid.addRow(1, new Label("密码："), tfPwd);
        grid.addRow(2, new Label("角色："), cbRole);

        Button btnSave = new Button("保存");
        btnSave.setOnAction(e -> {
            String uname = tfName.getText().trim();
            String upwd = tfPwd.getText().trim();
            String role = cbRole.getValue();
            if (uname.isEmpty() || upwd.isEmpty()) return;

            try (Connection c = DBUtil.getConn();
                 PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO Users (Uname, Upwd, Role) VALUES (?,?,?)")) {
                ps.setString(1, uname);
                ps.setString(2, upwd);
                ps.setString(3, role);
                ps.executeUpdate();
            } catch (SQLException ex) { ex.printStackTrace(); }
            dlg.close();
            refresh();
        });
        grid.add(btnSave, 1, 3);

        dlg.setScene(new Scene(grid, 350, 220));
        dlg.show();
    }

    private void deleteUser(int uid) {
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(
                 "DELETE FROM Users WHERE Uid=?")) {
            ps.setInt(1, uid);
            ps.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void resetPwd(int uid) {
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement(
                 "UPDATE Users SET Upwd='123456' WHERE Uid=?")) {
            ps.setInt(1, uid);
            ps.executeUpdate();
            showAlert("密码已重置为 123456");
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void refresh() {
        table.getItems().clear();
        try (Connection c = DBUtil.getConn();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Users");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Users u = new Users();
                u.setUid(rs.getInt("Uid"));
                u.setUname(rs.getString("Uname"));
                u.setUpwd(rs.getString("Upwd"));
                u.setRole(rs.getString("Role"));
                table.getItems().add(u);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public VBox getPane() { return pane; }
}
