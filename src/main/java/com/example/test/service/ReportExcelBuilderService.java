package com.example.test.service;

import com.example.test.model.Report;
import com.example.test.model.ReportData;
import com.example.test.model.ReportFilter;
import com.example.test.model.ReportFilterData;
import com.example.test.model.ReportTable;
import com.example.test.model.ReportTableColumn;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractXlsxView;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component("reportExcelBuilderService")
public class ReportExcelBuilderService extends AbstractXlsxView {

    Logger logger = LoggerFactory.getLogger(ReportExcelBuilderService.class);

    @Override
    protected void buildExcelDocument(Map<String, Object> model, Workbook workbook,
                                      HttpServletRequest request, HttpServletResponse response) {
        // --- GET Model Data
        ReportData data = (ReportData) model.get("data");

        Report info = data.getReportInfo();
        ReportTable table = data.getTable();

        String reportName = info.getName();

        List<ReportFilter> filters = data.getFilter();

        // --- Report Generator
        Sheet sheet = workbook.createSheet(reportName);

        setReportInfo(workbook, sheet, reportName, filters, table.getColumns().size(), table.getRows().size());
        setReportHeader(workbook, sheet, table.getColumns());
        setReportData(workbook, sheet, table.getRows());
        download(request, response, reportName);
    }

    // ── Report info: bank name, title, filter summary ────────────────────────
    private void setReportInfo(Workbook workbook, Sheet sheet, String reportName,
                                List<ReportFilter> filters, int totalColumn, int totalRow) {
        // --- Bank Name
        CellStyle bankNameStyle = workbook.createCellStyle();
        Font bankNameFont = workbook.createFont();
        bankNameFont.setFontName("Baskerville Old Face");
        bankNameFont.setFontHeightInPoints((short) 12);
        bankNameFont.setBold(true);
        bankNameFont.setColor(IndexedColors.ROYAL_BLUE.getIndex());
        bankNameStyle.setAlignment(HorizontalAlignment.LEFT);
        bankNameStyle.setFont(bankNameFont);

        Row row = sheet.createRow(0);
        Cell bankNameCell = row.createCell(0);
        bankNameCell.setCellValue("Lao Bank Ltd.");
        bankNameCell.setCellStyle(bankNameStyle);

        // when there is only one selected column, add 1 to be able to export
        if (totalColumn == 1) totalColumn += 1;

        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, totalColumn - 1));

        // --- Report Name
        CellStyle rptNameStyle = workbook.createCellStyle();
        Font rptNameFont = workbook.createFont();
        rptNameFont.setFontName("Baskerville Old Face");
        rptNameFont.setFontHeightInPoints((short) 10);
        rptNameFont.setBold(true);
        rptNameFont.setColor(IndexedColors.ROYAL_BLUE.getIndex());
        rptNameStyle.setAlignment(HorizontalAlignment.CENTER);
        rptNameStyle.setFont(rptNameFont);

        row = sheet.createRow(2);
        Cell rptNameCell = row.createCell(0);
        rptNameCell.setCellValue("Lao " + reportName);
        rptNameCell.setCellStyle(rptNameStyle);

        sheet.addMergedRegion(new CellRangeAddress(2, 2, 0, totalColumn - 1));

        // --- Filter Summary Row
        CellStyle filterStyle = workbook.createCellStyle();
        Font filterFont = workbook.createFont();
        filterFont.setFontName("Baskerville Old Face");
        filterFont.setFontHeightInPoints((short) 10);
        filterFont.setBold(true);
        filterFont.setColor(IndexedColors.ROYAL_BLUE.getIndex());
        filterStyle.setAlignment(HorizontalAlignment.CENTER);
        filterStyle.setFont(filterFont);

        row = sheet.createRow(3);
        Cell filterCell = row.createCell(0);
        filterCell.setCellValue(buildFilterText(filters));
        filterCell.setCellStyle(filterStyle);

        sheet.addMergedRegion(new CellRangeAddress(3, 3, 0, totalColumn - 1));
    }

    // ── Column headers – row 5 ───────────────────────────────────────────────
    private void setReportHeader(Workbook workbook, Sheet sheet, List<ReportTableColumn> columns) {
        if (columns == null) return;

        Font headerFont = workbook.createFont();
        headerFont.setFontHeightInPoints((short) 9);
        headerFont.setColor(IndexedColors.BLACK.getIndex());
        headerFont.setBold(true);

        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setAlignment(HorizontalAlignment.LEFT);
        headerStyle.setFillForegroundColor(IndexedColors.WHITE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setFont(headerFont);

        Row headerRow = sheet.createRow(5);
        int cellIndex = 0;

        for (int index = 0; index < columns.size(); index++) {
            // --- AutoWidth: first column narrow, rest standard
            if (cellIndex > 0) {
                sheet.setColumnWidth(cellIndex, 18 * 256);
            } else {
                sheet.setColumnWidth(cellIndex, 6 * 256);
            }

            Cell headerCell = headerRow.createCell(cellIndex);
            headerCell.setCellValue(columns.get(index).getNameEN());
            headerCell.setCellStyle(headerStyle);

            cellIndex += 1;
        }
    }

    // ── Data rows – starting from row 6 ─────────────────────────────────────
    private void setReportData(Workbook workbook, Sheet sheet, List<List<String>> rows) {

        Font dataFont = workbook.createFont();
        dataFont.setFontHeightInPoints((short) 9);

        int rownum = 6;

        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setBorderTop(BorderStyle.THIN);
        dataStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        dataStyle.setBorderBottom(BorderStyle.THIN);
        dataStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        dataStyle.setBorderLeft(BorderStyle.THIN);
        dataStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        dataStyle.setBorderRight(BorderStyle.THIN);
        dataStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());
        dataStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        dataStyle.setAlignment(HorizontalAlignment.LEFT);
        dataStyle.setFont(dataFont);

        for (int i = 0; i < rows.size(); i++) {
            Row row = sheet.createRow(rownum++);
            for (int j = 0; j < rows.get(i).size(); j++) {
                Cell cell = row.createCell(j);
                cell.setCellValue(rows.get(i).get(j));
                cell.setCellStyle(dataStyle);
            }
        }
    }

    // ── Set Content-Disposition download header ──────────────────────────────
    private void download(HttpServletRequest request, HttpServletResponse response, String reportName) {
        // --- Get Current Date
        Date currentDate = new Date();
        DateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String strCurrentDate = dateFormat.format(currentDate);

        // --- Build The File Name
        StringBuilder fileName = new StringBuilder();
        reportName = reportName.replaceAll(" ", "_");
        strCurrentDate = strCurrentDate.replaceAll(" ", "_");
        fileName.append(reportName);
        fileName.append("_");
        fileName.append(strCurrentDate);
        fileName.append(".xlsx");

        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
    }

    // ── Build filter summary string for Excel header ─────────────────────────
    private String buildFilterText(List<ReportFilter> filters) {
        String filterCellValue = "";
        int filterIndex = 0;

        for (ReportFilter filter : filters) {
            if (filterIndex > 0) filterCellValue = filterCellValue + ", ";

            if ("SELECT".equals(filter.getType())) {
                if (filter.getDataSource() != null && filter.getDataSource().size() > 0) {
                    ReportFilterData filterData = filter.getDataSource().stream()
                            .filter(data -> data.getFilterName().equals(filter.getName()))
                            .findFirst().get();
                    filterCellValue = filterCellValue + filter.getLabelEN() + ": " + filterData.getText();
                } else {
                    filterCellValue = filterCellValue + filter.getLabelEN() + ": ";
                }
            } else {
                filterCellValue = filterCellValue + filter.getLabelEN() + ": " + filter.getValue();
            }

            filterIndex += 1;
        }

        return filterCellValue;
    }
}
