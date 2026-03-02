package com.example.test.model;

public class ReportFilterData {

    private String filterName;
    private String text;
    private String value;

    public ReportFilterData() {}

    public ReportFilterData(String filterName, String text, String value) {
        this.filterName = filterName;
        this.text = text;
        this.value = value;
    }

    public String getFilterName() { return filterName; }
    public void setFilterName(String filterName) { this.filterName = filterName; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
}
