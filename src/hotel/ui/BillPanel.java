package hotel.ui;

import hotel.dao.BillDAO;
import hotel.entity.Bill;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Map;

public class BillPanel {
    private BillDAO dao = new BillDAO();
    private TableView<Bill> table = new TableView<>();
    private int page = 1, size = 8, total;
    private Label lblPage = new Label();
    private Label lblRevenue = new Label();
    private VBox pane;

    public BillPanel() {
        pane = new VBox(10);
        pane.setPadding(new Insets(10));
        initTable();
        pane.getChildren().addAll(createToolbar(), table, createPager());
        refresh();
    }

    private void initTable() {
        String[] cols = {"账单编号","费用类型","金额","时间","已结清","住宿编号"};
        String[] props = {"bid","btype","amount","btime","paid","sid"};
        for (int i = 0; i < cols.length; i++) {
            TableColumn<Bill, String> c = new TableColumn<>(cols[i]);
            c.setCellValueFactory(new PropertyValueFactory<>(props[i]));
            table.getColumns().add(c);
        }
        table.setPrefHeight(400);
    }

    private HBox createToolbar() {
        HBox bar = new HBox(10);
        Button btnRefresh = new Button("刷新");
        Button btnExport = new Button("导出 Excel 报表");

        btnRefresh.setOnAction(e -> refresh());
        btnExport.setOnAction(e -> exportExcel());

        bar.getChildren().addAll(btnRefresh, btnExport, lblRevenue);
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

    /**
     * 导出 Excel 报表（加分项：导出 Excel/PDF 报表）
     */
    private void exportExcel() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("保存报表");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Excel 文件", "*.xlsx"));
        chooser.setInitialFileName("宾馆账单报表.xlsx");
        File file = chooser.showSaveDialog(pane.getScene().getWindow());
        if (file == null) return;

        try (Workbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet("账单报表");
            int r = 0;

            // 标题
            Row titleRow = sheet.createRow(r++);
            titleRow.createCell(0).setCellValue("宾馆住宿管理系统 - 账单报表");

            // 当天收入
            r++;
            Row todayRow = sheet.createRow(r++);
            todayRow.createCell(0).setCellValue("当天已结清收入：");
            todayRow.createCell(1).setCellValue(dao.todayRevenue());

            // 总收入
            Row totalRow = sheet.createRow(r++);
            totalRow.createCell(0).setCellValue("历史总收入：");
            totalRow.createCell(1).setCellValue(dao.totalRevenue());

            // 按类型汇总
            r++;
            Map<String, Double> revenueMap = dao.revenueByType();
            Row typeHdr = sheet.createRow(r++);
            typeHdr.createCell(0).setCellValue("费用类型");
            typeHdr.createCell(1).setCellValue("合计金额");
            for (Map.Entry<String, Double> e : revenueMap.entrySet()) {
                Row rr = sheet.createRow(r++);
                rr.createCell(0).setCellValue(e.getKey());
                rr.createCell(1).setCellValue(e.getValue());
            }

            // 总账单明细
            r++;
            Row billHdr = sheet.createRow(r++);
            billHdr.createCell(0).setCellValue("账单编号");
            billHdr.createCell(1).setCellValue("费用类型");
            billHdr.createCell(2).setCellValue("金额");
            billHdr.createCell(3).setCellValue("归属(住宿编号)");
            billHdr.createCell(4).setCellValue("生成时间");
            billHdr.createCell(5).setCellValue("已结清");

            for (Bill b : dao.findAll()) {
                Row rr = sheet.createRow(r++);
                rr.createCell(0).setCellValue(b.getBid());
                rr.createCell(1).setCellValue(b.getBtype());
                rr.createCell(2).setCellValue(b.getAmount());
                rr.createCell(3).setCellValue(b.getSid());
                rr.createCell(4).setCellValue(b.getBtime() != null ? b.getBtime().toString().replace("T", " ") : "");
                rr.createCell(5).setCellValue(b.getPaid() == 1 ? "是" : "否");
            }

            // 自动列宽
            for (int i = 0; i < 6; i++) sheet.autoSizeColumn(i);

            try (FileOutputStream fos = new FileOutputStream(file)) {
                wb.write(fos);
            }
            showAlert("报表已导出到：" + file.getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("导出失败：" + e.getMessage());
        }
    }

    private void refresh() {
        total = dao.count();
        table.getItems().clear();
        table.getItems().addAll(dao.findByPage(page, size));
        int maxPage = (int) Math.ceil((double) total / size);
        lblPage.setText("第 " + page + "/" + maxPage + " 页，共 " + total + " 条");

        // 更新收入统计
        Map<String, Double> map = dao.revenueByType();
        double totalRevenue = dao.totalRevenue();
        lblRevenue.setText("总收入：¥" + String.format("%.2f", totalRevenue) +
                "  房费：" + map.getOrDefault("房费", 0.0) +
                "  赔偿：" + map.getOrDefault("赔偿", 0.0) +
                "  其他：" + map.getOrDefault("其他", 0.0));
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public VBox getPane() { return pane; }
}
