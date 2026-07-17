package hotel.ui;

import hotel.entity.Users;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class MainFrame {
    private Users user;
    private Stage stage;

    public MainFrame(Users user) {
        this.user = user;
    }

    public void show() {
        stage = new Stage();
        stage.setTitle("宾馆住宿管理系统 - " + user.getRole() + "：" + user.getUname());
        stage.setWidth(960);
        stage.setHeight(680);

        TabPane tabPane = new TabPane();

        // 客房管理 Tab
        Tab roomTab = new Tab("客房管理");
        roomTab.setClosable(false);
        roomTab.setContent(new RoomPanel().getPane());
        tabPane.getTabs().add(roomTab);

        // 客人管理 Tab
        Tab guestTab = new Tab("客人管理");
        guestTab.setClosable(false);
        guestTab.setContent(new GuestPanel().getPane());
        tabPane.getTabs().add(guestTab);

        // 住宿管理 Tab
        Tab stayTab = new Tab("住宿管理");
        stayTab.setClosable(false);
        stayTab.setContent(new StayPanel().getPane());
        tabPane.getTabs().add(stayTab);

        // 账单 & 报表 Tab
        Tab billTab = new Tab("账单与报表");
        billTab.setClosable(false);
        billTab.setContent(new BillPanel().getPane());
        tabPane.getTabs().add(billTab);

        // 用户管理 Tab（仅管理员可见）
        if ("管理员".equals(user.getRole())) {
            Tab userTab = new Tab("用户管理");
            userTab.setClosable(false);
            userTab.setContent(new UserPanel().getPane());
            tabPane.getTabs().add(userTab);
        }

        BorderPane root = new BorderPane();
        root.setTop(new Label("  当前用户：" + user.getUname() + "（" + user.getRole() + "）"));
        root.setCenter(tabPane);

        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }
}
