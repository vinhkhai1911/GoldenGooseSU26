package com.example.datn_su26.service;

import com.example.datn_su26.dto.RevenueInvoiceRow;
import com.example.datn_su26.dto.RevenueStatistics;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

@Service
public class RevenueExcelExportService {

    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void write(RevenueStatistics statistics, OutputStream outputStream) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle amountStyle = workbook.createCellStyle();
            amountStyle.setDataFormat(workbook.createDataFormat().getFormat("#,##0 \"đ\""));
            CellStyle boldAmountStyle = workbook.createCellStyle();
            boldAmountStyle.cloneStyleFrom(amountStyle);
            boldAmountStyle.setFont(createBoldFont(workbook, IndexedColors.BLACK));

            Sheet summarySheet = workbook.createSheet("Tổng hợp");
            summarySheet.setColumnWidth(0, 30 * 256);
            summarySheet.setColumnWidth(1, 24 * 256);
            Row title = summarySheet.createRow(0);
            title.createCell(0).setCellValue("BÁO CÁO DOANH THU - Gold Goose");
            title.getCell(0).setCellStyle(headerStyle);

            writeSummaryRow(summarySheet, 2, "Kỳ thống kê", statistics.periodLabel(), null);
            writeSummaryRow(summarySheet, 3, "Từ ngày", statistics.fromDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), null);
            writeSummaryRow(summarySheet, 4, "Đến ngày", statistics.toDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), null);
            writeSummaryRow(summarySheet, 5, "Số hóa đơn", statistics.invoiceCount(), null);
            writeSummaryRow(summarySheet, 6, "Tổng thu tiền mặt", statistics.cashAmount(), amountStyle);
            writeSummaryRow(summarySheet, 7, "Tổng thu chuyển khoản", statistics.transferAmount(), amountStyle);
            writeSummaryRow(summarySheet, 8, "TỔNG THU", statistics.totalAmount(), boldAmountStyle);

            Sheet detailSheet = workbook.createSheet("Chi tiết hóa đơn");
            String[] headers = {"Mã hóa đơn", "Ngày tạo", "Phương thức", "Tổng tiền"};
            Row headerRow = detailSheet.createRow(0);
            for (int index = 0; index < headers.length; index++) {
                Cell cell = headerRow.createCell(index);
                cell.setCellValue(headers[index]);
                cell.setCellStyle(headerStyle);
            }
            int rowIndex = 1;
            for (RevenueInvoiceRow invoice : statistics.invoices()) {
                Row row = detailSheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(invoice.invoiceId() == null ? "" : invoice.invoiceId().toString());
                row.createCell(1).setCellValue(invoice.createdAt() == null ? "" : DATE_TIME_FORMAT.format(invoice.createdAt()));
                row.createCell(2).setCellValue(invoice.paymentMethodLabel());
                Cell amountCell = row.createCell(3);
                amountCell.setCellValue(invoice.amount() == null ? 0D : invoice.amount().doubleValue());
                amountCell.setCellStyle(amountStyle);
            }
            detailSheet.setColumnWidth(0, 16 * 256);
            detailSheet.setColumnWidth(1, 22 * 256);
            detailSheet.setColumnWidth(2, 22 * 256);
            detailSheet.setColumnWidth(3, 20 * 256);
            detailSheet.createFreezePane(0, 1);

            workbook.write(outputStream);
        }
    }

    private void writeSummaryRow(Sheet sheet, int rowIndex, String label, Object value, CellStyle valueStyle) {
        Row row = sheet.createRow(rowIndex);
        row.createCell(0).setCellValue(label);
        Cell valueCell = row.createCell(1);
        if (value instanceof BigDecimal amount) {
            valueCell.setCellValue(amount.doubleValue());
        } else if (value instanceof Number number) {
            valueCell.setCellValue(number.doubleValue());
        } else {
            valueCell.setCellValue(value == null ? "" : value.toString());
        }
        if (valueStyle != null) {
            valueCell.setCellStyle(valueStyle);
        }
    }

    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(createBoldFont(workbook, IndexedColors.WHITE));
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setBorderBottom(BorderStyle.THIN);
        return style;
    }

    private org.apache.poi.ss.usermodel.Font createBoldFont(Workbook workbook, IndexedColors color) {
        org.apache.poi.ss.usermodel.Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(color.getIndex());
        return font;
    }
}
