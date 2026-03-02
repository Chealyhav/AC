package com.example.test.model;

public class ReportTableColumn {

    private String nameEN;
    private String nameLocal;
    private String field;

    public ReportTableColumn() {}

    public ReportTableColumn(String nameEN, String nameLocal, String field) {
        this.nameEN = nameEN;
        this.nameLocal = nameLocal;
        this.field = field;
    }

    public String getNameEN() { return nameEN; }
    public void setNameEN(String nameEN) { this.nameEN = nameEN; }

    public String getNameLocal() { return nameLocal; }
    public void setNameLocal(String nameLocal) { this.nameLocal = nameLocal; }

    public String getField() { return field; }
    public void setField(String field) { this.field = field; }
}
