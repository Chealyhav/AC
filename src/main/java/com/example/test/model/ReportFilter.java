package com.example.test.model;

import java.util.List;

public class ReportFilter {

    /** "TEXT", "DATE", "SELECT" */
    private String type;
    private String name;
    private String label;
    private String labelEN;
    private String value;
    private List<ReportFilterData> dataSource;

    public ReportFilter() {}

    public ReportFilter(String type, String name, String label, String labelEN, String value) {
        this.type = type;
        this.name = name;
        this.label = label;
        this.labelEN = labelEN;
        this.value = value;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public String getLabelEN() { return labelEN; }
    public void setLabelEN(String labelEN) { this.labelEN = labelEN; }

    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    public List<ReportFilterData> getDataSource() { return dataSource; }
    public void setDataSource(List<ReportFilterData> dataSource) { this.dataSource = dataSource; }
}
