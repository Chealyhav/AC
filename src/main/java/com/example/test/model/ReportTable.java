package com.example.test.model;

import java.util.List;

public class ReportTable {

    private List<ReportTableColumn> columns;
    private List<List<String>> rows;

    public ReportTable() {}

    public ReportTable(List<ReportTableColumn> columns, List<List<String>> rows) {
        this.columns = columns;
        this.rows = rows;
    }

    public List<ReportTableColumn> getColumns() { return columns; }
    public void setColumns(List<ReportTableColumn> columns) { this.columns = columns; }

    public List<List<String>> getRows() { return rows; }
    public void setRows(List<List<String>> rows) { this.rows = rows; }
}
