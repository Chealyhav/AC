package com.example.test.controller;

import com.example.test.model.AccountStatement;
import com.example.test.model.AccountTransaction;
import com.example.test.service.AccountStatementPdfService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class AccountStatementController {

    @Autowired
    private AccountStatementPdfService accountStatementPdfService;

    // ─── GET /account-statement ─── Show filter page ────────────────────────
    @GetMapping("/account-statement")
    public String accountStatement(Model model) {
        return "account-statement";
    }

    // ─── POST /account-statement/download/pdf ─── Export PDF ────────────────
    @PostMapping("/account-statement/download/pdf")
    public ModelAndView downloadStatementPdf(
            @RequestParam(defaultValue = "")           String accountNo,
            @RequestParam(defaultValue = "01/02/26")   String fromDate,
            @RequestParam(defaultValue = "24/03/26")   String toDate,
            @RequestParam(defaultValue = "LAK")        String currency) {

        // ── Build account header ─────────────────────────────────────────────
        AccountStatement acct = buildMockAccount(accountNo, fromDate, toDate, currency);

        // ── Build transaction list ────────────────────────────────────────────
        List<AccountTransaction> txns = buildMockTransactions();

        // ── Return PDF view ──────────────────────────────────────────────────
        ModelAndView mav = new ModelAndView(accountStatementPdfService);
        mav.addObject("account",      acct);
        mav.addObject("transactions", txns);
        return mav;
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  Mock data helpers (replace with real DB queries)
    // ═══════════════════════════════════════════════════════════════════════

    private AccountStatement buildMockAccount(String accountNo, String fromDate,
                                               String toDate,   String currency) {
        String number = accountNo.isBlank() ? "383092-10" : accountNo;
        return new AccountStatement(
                "Sunanta Nititham",
                number,
                currency.isBlank() ? "LAK" : currency,
                "Dongnasok tay, Sikhottabong, Vientiane Capital",
                fromDate,
                toDate,
                BigDecimal.ZERO
        );
    }

    private List<AccountTransaction> buildMockTransactions() {
        List<AccountTransaction> list = new ArrayList<>();

        // Mirrors the ACLEDA-style sample data from the screenshot
        list.add(tx("04 MAR 26", "Cash Deposit",             "FT2606300860",    "04 MAR 26",
                new BigDecimal("50000.00"),      new BigDecimal("50000.00")));

        list.add(tx("19 MAR 26", "Other Transfer Debit\nTUP60786543799", "FT26078626Q9\\B01", "19 MAR 26",
                new BigDecimal("-5000.00"),      new BigDecimal("45000.00")));

        list.add(tx("19 MAR 26", "Other Transfer Credit\nQR BCEL-ACLE", "FT260782D4GV\\B01", "19 MAR 26",
                new BigDecimal("200000000.00"),  new BigDecimal("200045000.00")));

        list.add(tx("19 MAR 26", "Other Transfer Credit\nQR BCEL-ACLE", "FT26078GT079\\B01", "19 MAR 26",
                new BigDecimal("36800000.00"),   new BigDecimal("236845000.00")));

        list.add(tx("19 MAR 26", "Other Transfer Debit\nTUP60786576272", "FT26078Z1HKD\\B01", "19 MAR 26",
                new BigDecimal("-200000.00"),     new BigDecimal("236645000.00")));

        list.add(tx("19 MAR 26", "Other Transfer Debit\nTUP60786577024", "FT26078RK7Z5\\B01", "19 MAR 26",
                new BigDecimal("-200000.00"),     new BigDecimal("236445000.00")));

        list.add(tx("19 MAR 26", "Other Transfer Debit\nQR60786601622JDB", "FT26078HB9G8\\B01", "19 MAR 26",
                new BigDecimal("-200040000.00"), new BigDecimal("36405000.00")));

        list.add(tx("19 MAR 26", "Other Transfer Debit\nQR60786602231JDB", "FT26078KK0W8\\B01", "19 MAR 26",
                new BigDecimal("-36015500.00"),  new BigDecimal("389500.00")));

        list.add(tx("23 MAR 26", "Other Transfer Debit\nQR60798448153BCE", "FT26082LLS4P\\B01", "20 MAR 26",
                new BigDecimal("-301000.00"),     new BigDecimal("88500.00")));

        list.add(tx("23 MAR 26", "Other Transfer Debit\nTUP60798446642",   "FT260825JQPF\\B01", "20 MAR 26",
                new BigDecimal("-5000.00"),       new BigDecimal("83500.00")));

        return list;
    }

    private AccountTransaction tx(String postDate, String desc, String ref,
                                   String valueDate, BigDecimal amount, BigDecimal balance) {
        return new AccountTransaction(postDate, desc, ref, valueDate, amount, balance);
    }
}
