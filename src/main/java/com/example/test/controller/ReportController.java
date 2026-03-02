package com.example.test.controller;

import com.example.test.model.*;
import com.example.test.service.ReportExcelBuilderService;
import com.example.test.service.ReportPdfBuilderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;

@Controller
public class ReportController {

    @Autowired
    private ReportExcelBuilderService reportExcelBuilderService;

    @Autowired
    private ReportPdfBuilderService reportPdfBuilderService;

    // ─── GET /report  ─── Show the report filter page ─────────────────────
    @GetMapping("/report")
    public String report(Model model) {
        return "report";
    }

    // ─── POST /report/download  ─── Export as Excel ────────────────────────
    @PostMapping("/report/download")
    public ModelAndView reportDownload(
            @RequestParam(defaultValue = "2026-01-01") String fromDate,
            @RequestParam(defaultValue = "2026-12-31") String toDate,
            @RequestParam(defaultValue = "ALL")        String txnType,
            @RequestParam(defaultValue = "ALL")        String branch,
            @RequestParam(defaultValue = "ALL")        String currency,
            @RequestParam(defaultValue = "")           String accountNo) {

        ReportData data = buildReportData(fromDate, toDate, txnType, branch, currency, accountNo);
        ModelAndView mav = new ModelAndView(reportExcelBuilderService);
        mav.addObject("data", data);
        return mav;
    }

    // ─── POST /report/download/pdf  ─── Export as PDF ─────────────────────────
    @PostMapping("/report/download/pdf")
    public ModelAndView reportDownloadPdf(
            @RequestParam(defaultValue = "2026-01-01") String fromDate,
            @RequestParam(defaultValue = "2026-12-31") String toDate,
            @RequestParam(defaultValue = "ALL")        String txnType,
            @RequestParam(defaultValue = "ALL")        String branch,
            @RequestParam(defaultValue = "ALL")        String currency,
            @RequestParam(defaultValue = "")           String accountNo) {

        ReportData data = buildReportData(fromDate, toDate, txnType, branch, currency, accountNo);

        ModelAndView mav = new ModelAndView(reportPdfBuilderService);
        mav.addObject("data", data);
        return mav;
    }

    // ─── Helpers ──────────────────────────────────────────────────────────

    private ReportData buildReportData(String fromDate, String toDate,
                                        String txnType, String branch,
                                        String currency, String accountNo) {
        // 1. Meta
        Report reportInfo = new Report("Transaction Report", "Statement entry ledger");

        // 2. Filters
        List<ReportFilter> filters = new ArrayList<>();
        filters.add(new ReportFilter("DATE", "fromDate", "From Date", "From Date", fromDate));
        filters.add(new ReportFilter("DATE", "toDate",   "To Date",   "To Date",   toDate));

        ReportFilter txnFilter = new ReportFilter("SELECT", "txnType", "Trans. Type", "Trans. Type", txnType);
        txnFilter.setDataSource(List.of(new ReportFilterData("txnType", resolveLabel(txnType, Map.of(
                "FT","FT – Fund Transfer","DR","DR – Debit","CR","CR – Credit","ALL","All Types")), txnType)));
        filters.add(txnFilter);

        ReportFilter branchFilter = new ReportFilter("SELECT", "branch", "Branch", "Branch", branch);
        branchFilter.setDataSource(List.of(new ReportFilterData("branch", resolveLabel(branch, Map.of(
                "BNK","BNK – Bank","B01","B01 – Branch 01","ALL","All Branches")), branch)));
        filters.add(branchFilter);

        ReportFilter currencyFilter = new ReportFilter("SELECT", "currency", "Currency", "Currency", currency);
        currencyFilter.setDataSource(List.of(new ReportFilterData("currency",
                "ALL".equals(currency) ? "All Currencies" : currency, currency)));
        filters.add(currencyFilter);

        if (!accountNo.isBlank()) {
            filters.add(new ReportFilter("TEXT", "accountNo", "Account No.", "Account No.", accountNo));
        }

        // 3. Columns
        List<ReportTableColumn> columns = Arrays.asList(
                new ReportTableColumn("#",                "#",                "no"),
                new ReportTableColumn("Record Type",      "Record Type",      "recType"),
                new ReportTableColumn("Value Date",       "Value Date",       "valueDate"),
                new ReportTableColumn("Maturity Date",    "Maturity Date",    "maturityDate"),
                new ReportTableColumn("Transaction Ref.", "Transaction Ref.", "txnRef"),
                new ReportTableColumn("Account No.",      "Account No.",      "accountNo"),
                new ReportTableColumn("Ref. 2",           "Ref. 2",           "ref2"),
                new ReportTableColumn("Product Code",     "Product Code",     "productCode"),
                new ReportTableColumn("Currency",         "Currency",         "currency"),
                new ReportTableColumn("Rate",             "Rate",             "rate"),
                new ReportTableColumn("Amount",           "Amount",           "amount"),
                new ReportTableColumn("Charge",           "Charge",           "charge"),
                new ReportTableColumn("Narrative",        "Narrative",        "narrative"),
                new ReportTableColumn("Seq No.",          "Seq No.",          "seqNo"),
                new ReportTableColumn("Batch Ref.",       "Batch Ref.",       "batchRef"),
                new ReportTableColumn("Trans. Type",      "Trans. Type",      "txnType"),
                new ReportTableColumn("Source",           "Source",           "source"),
                new ReportTableColumn("Fld 17",           "Fld 17",           "fld17"),
                new ReportTableColumn("Fld 18",           "Fld 18",           "fld18"),
                new ReportTableColumn("Ref. ID",          "Ref. ID",          "refId"),
                new ReportTableColumn("Booking DateTime", "Booking DateTime", "bookingDt"),
                new ReportTableColumn("Branch",           "Branch",           "branch"),
                new ReportTableColumn("Batch No.",        "Batch No.",        "batchNo"),
                new ReportTableColumn("Entry ID",         "Entry ID",         "entryId")
        );

        // 4. Rows (filtered + re-numbered)
        List<List<String>> filtered = filterRows(buildAllMockRows(), txnType, branch, currency, accountNo);
        int counter = 1;
        for (List<String> row : filtered) { row.set(0, String.valueOf(counter++)); }

        return new ReportData(reportInfo, filters, new ReportTable(columns, filtered));
    }

    private String resolveLabel(String key, Map<String,String> map) {
        return map.getOrDefault(key, key);
    }

    private List<List<String>> filterRows(List<List<String>> rows,
                                           String txnType, String branch,
                                           String currency, String accountNo) {
        List<List<String>> result = new ArrayList<>();
        for (List<String> row : rows) {
            boolean ok = ("ALL".equals(txnType)  || row.get(15).equals(txnType))
                      && ("ALL".equals(branch)   || row.get(21).equals(branch))
                      && ("ALL".equals(currency) || row.get(8).equals(currency))
                      && (accountNo.isBlank()    || row.get(4).toLowerCase().contains(accountNo.toLowerCase()));
            if (ok) result.add(row);
        }
        return result;
    }

    private List<List<String>> buildAllMockRows() {
        List<List<String>> rows = new ArrayList<>();

        // ── Core mockup rows from user's sample data ──────────────────────
        rows.add(row("1","STMT.ENTRY","26 JAN 2026","15 OCT 2026","FT2604100000U",    "LAK1999001010001","","19990","LAK","","-200","","INTERCO ENTRY ||100919","182","","FT","ITD.TEST","","","FT2604100000U","2026-02-10 10:01:31","BNK","260413609100031","260413609100031.030001"));
        rows.add(row("2","STMT.ENTRY","26 JAN 2026","15 OCT 2026","FT2604100000U",    "LAK1999001010001","","19990","LAK","","200", "","INTERCO ENTRY ||100926","183","","FT","ITD.TEST","","","FT2604100000U","2026-02-10 10:01:31","BNK","260413609100031","260413609100031.030002"));
        rows.add(row("3","STMT.ENTRY","26 JAN 2026","15 OCT 2026","FT2604100000U/BNK","10091911",        "","6010", "LAK","","-200","","",                       "213","","FT","ITD.TEST","","","FT2604100000U","2026-02-10 10:01:31","B01","260413609100031","260413609100031.040001"));
        rows.add(row("4","STMT.ENTRY","26 JAN 2026","26 JAN 2026","FT2604100000U/BNK","10092611",        "","6010", "LAK","","200", "","",                       "213","","FT","ITD.TEST","","","FT2604100000U","2026-02-10 10:01:31","B01","260413609100031","260413609100031.040002"));

        // ── Additional generated rows ─────────────────────────────────────
        String[] branches  = {"BNK","B01","BNK","BNK","B01"};
        String[] products  = {"19990","6010","19990","6010","19990"};
        String[] accounts  = {"LAK1999001010001","10091911","LAK1999001010002","10092611","LAK1999001010003"};
        for (int i = 5; i <= 30; i++) {
            boolean neg    = i % 2 == 0;
            String  br     = branches[i % branches.length];
            String  prod   = products[i % products.length];
            String  acc    = accounts[i % accounts.length];
            String  amount = neg ? String.valueOf(-(i * 100)) : String.valueOf(i * 100);
            rows.add(row(
                String.valueOf(i),
                "STMT.ENTRY","26 JAN 2026","26 JAN 2026",
                "FT26041000" + String.format("%02d", i) + "A",
                acc, "", prod, "LAK", "", amount, "",
                "AUTO ENTRY ||" + (10000 + i),
                String.valueOf(200 + i),"","FT","ITD.TEST","","",
                "FT26041000" + String.format("%02d", i) + "A",
                "2026-02-10 10:01:31", br,
                "26041360910003" + i,
                "26041360910003" + i + ".050001"
            ));
        }
        return rows;
    }

    private List<String> row(String... values) {
        return new ArrayList<>(Arrays.asList(values));
    }
}