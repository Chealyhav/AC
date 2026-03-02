package com.example.test.service;

import com.example.test.model.Report;
import com.example.test.model.ReportData;
import com.example.test.model.ReportFilter;
import com.example.test.model.ReportFilterData;
import com.example.test.model.ReportTable;
import com.example.test.model.ReportTableColumn;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractPdfView;

import java.awt.Color;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component("reportPdfBuilderService")
public class ReportPdfBuilderService extends AbstractPdfView {

    Logger logger = LoggerFactory.getLogger(ReportPdfBuilderService.class);

    @Override
    protected void buildPdfDocument(Map<String, Object> model, Document document,
                                    PdfWriter writer, HttpServletRequest request,
                                    HttpServletResponse response) throws DocumentException {
        // --- GET Model Data
        ReportData data = (ReportData) model.get("data");

        Report info = data.getReportInfo();
        ReportTable table = data.getTable();

        String reportName = info.getName();

        List<ReportFilter> filters = data.getFilter();

        // --- Configure page: landscape for wide tables
        document.setPageSize(PageSize.A4.rotate());
        document.setMargins(30, 30, 30, 30);
        document.open();

        setReportInfo(document, reportName, filters);
        setReportHeader(document, table.getColumns());
        setReportData(document, table.getColumns(), table.getRows());
        download(request, response, reportName);

        logger.info("PDF report '{}' generated successfully.", reportName);
    }

    // ── Bank name, report title, filter summary ──────────────────────────────
    private void setReportInfo(Document document, String reportName,
                                List<ReportFilter> filters) throws DocumentException {

        Color royalBlue = new Color(0, 82, 147);

        // --- Bank Name
        Font bankFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, royalBlue);
        Paragraph bankName = new Paragraph("Lao Bank Ltd.", bankFont);
        bankName.setAlignment(Element.ALIGN_LEFT);
        bankName.setSpacingAfter(2f);
        document.add(bankName);

        // --- Report Name
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, royalBlue);
        Paragraph title = new Paragraph("Lao " + reportName, titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(2f);
        document.add(title);

        // --- Filter Summary
        Font filterFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, royalBlue);
        Paragraph filterRow = new Paragraph(buildFilterText(filters), filterFont);
        filterRow.setAlignment(Element.ALIGN_CENTER);
        filterRow.setSpacingAfter(10f);
        document.add(filterRow);
    }

    // ── Column header row ────────────────────────────────────────────────────
    private void setReportHeader(Document document,
                                  List<ReportTableColumn> columns) throws DocumentException {
        if (columns == null || columns.isEmpty()) return;

        PdfPTable table = new PdfPTable(columns.size());
        table.setWidthPercentage(100);
        table.setSpacingBefore(4f);

        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.BLACK);
        Color headerBg = new Color(220, 230, 241);

        for (ReportTableColumn col : columns) {
            PdfPCell cell = new PdfPCell(new Phrase(col.getNameEN(), headerFont));
            cell.setBackgroundColor(headerBg);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cell.setPadding(5f);
            table.addCell(cell);
        }

        document.add(table);
    }

    // ── Data rows ────────────────────────────────────────────────────────────
    private void setReportData(Document document, List<ReportTableColumn> columns,
                                List<List<String>> rows) throws DocumentException {
        if (rows == null || rows.isEmpty()) return;

        PdfPTable table = new PdfPTable(columns.size());
        table.setWidthPercentage(100);

        Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
        Color altBg = new Color(240, 248, 255);

        for (int i = 0; i < rows.size(); i++) {
            Color rowBg = (i % 2 == 0) ? Color.WHITE : altBg;
            List<String> cells = rows.get(i);
            for (int j = 0; j < cells.size(); j++) {
                PdfPCell cell = new PdfPCell(new Phrase(cells.get(j), dataFont));
                cell.setBackgroundColor(rowBg);
                cell.setHorizontalAlignment(Element.ALIGN_LEFT);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setPadding(4f);
                table.addCell(cell);
            }
        }

        document.add(table);
    }

    // ── Set Content-Disposition download header ──────────────────────────────
    private void download(HttpServletRequest request, HttpServletResponse response,
                          String reportName) {
        // --- Get Current Date
        String strCurrentDate = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

        // --- Build The File Name
        StringBuilder fileName = new StringBuilder();
        reportName = reportName.replaceAll(" ", "_");
        fileName.append(reportName);
        fileName.append("_");
        fileName.append(strCurrentDate);
        fileName.append(".pdf");

        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
    }

    // ── Build filter summary string ───────────────────────────────────────────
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