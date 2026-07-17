package hotel.ui;

import hotel.dao.UsersDAO;
import hotel.entity.Users;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class LoginDialog {
    private UsersDAO dao = new UsersDAO();
    private Stage stage;

    public void show() {
        stage = new Stage();
        stage.setTitle("宾馆住宿管理系统 - 登录");

        Label title = new Label("宾馆住宿管理系统");
        title.setStyle("-fx-font-size:20;-fx-font-weight:bold;");

        Label lblUser = new Label("用户名：");
        TextField tfUser = new TextField();
        Label lblPwd = new Label("密　码：");
        PasswordField tfPwd = new PasswordField();
        Button btnLogin = new Button("登 录");
        btnLogin.setPrefWidth(200);
        Label lblMsg = new Label();
        lblMsg.setStyle("-fx-text-fill:red;");

        btnLogin.setOnAction(e -> {
            String uname = tfUser.getText().trim();
            String upwd = tfPwd.getText().trim();
            if (uname.isEmpty() || upwd.isEmpty()) {
                lblMsg.setText("请输入用户名和密码！");
                return;
            }
            try {
                Users u = dao.login(uname, upwd);
                if (u != null) {
                    stage.close();
                    new MainFrame(u).show();
                } else {
                    lblMsg.setText("用户名或密码错误！");
                }
            } catch (Exception ex) {
                lblMsg.setText("系统错误：" + ex.getMessage());
                ex.printStackTrace();
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10); grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.add(title, 0, 0, 2, 1);
        grid.add(lblUser, 0, 1);
        grid.add(tfUser, 1, 1);
        grid.add(lblPwd, 0, 2);
        grid.add(tfPwd, 1, 2);
        grid.add(btnLogin, 0, 3, 2, 1);
        grid.add(lblMsg, 0, 4, 2, 1);

        Scene scene = new Scene(grid, 400, 280);
        stage.setScene(scene);
        stage.show();
    }
}
