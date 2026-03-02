package com.example.test.model;

import java.util.List;

public class ReportData {

    private Report reportInfo;
    private List<ReportFilter> filter;
    private ReportTable table;

    public ReportData() {}

    public ReportData(Report reportInfo, List<ReportFilter> filter, ReportTable table) {
        this.reportInfo = reportInfo;
        this.filter = filter;
        this.table = table;
    }

    public Report getReportInfo() { return reportInfo; }
    public void setReportInfo(Report reportInfo) { this.reportInfo = reportInfo; }

    public List<ReportFilter> getFilter() { return filter; }
    public void setFilter(List<ReportFilter> filter) { this.filter = filter; }

    public ReportTable getTable() { return table; }
    public void setTable(ReportTable table) { this.table = table; }
}
