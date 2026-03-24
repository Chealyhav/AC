package com.example.test.model;

import java.math.BigDecimal;
import java.util.List;

public class AccountStatement {

    private String accountName;
    private String accountNumber;
    private String currency;
    private String address;
    private String fromDate;
    private String toDate;
    private BigDecimal openingBalance;
    private BigDecimal closingBalance;
    private List<AccountTransaction> transactions;

    public AccountStatement() {}

    public AccountStatement(String accountName, String accountNumber, String currency,
                            String address, String fromDate, String toDate,
                            BigDecimal openingBalance) {
        this.accountName    = accountName;
        this.accountNumber  = accountNumber;
        this.currency       = currency;
        this.address        = address;
        this.fromDate       = fromDate;
        this.toDate         = toDate;
        this.openingBalance = openingBalance;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────

    public String getAccountName()                      { return accountName; }
    public void   setAccountName(String v)              { this.accountName = v; }

    public String getAccountNumber()                    { return accountNumber; }
    public void   setAccountNumber(String v)            { this.accountNumber = v; }

    public String getCurrency()                         { return currency; }
    public void   setCurrency(String v)                 { this.currency = v; }

    public String getAddress()                          { return address; }
    public void   setAddress(String v)                  { this.address = v; }

    public String getFromDate()                         { return fromDate; }
    public void   setFromDate(String v)                 { this.fromDate = v; }

    public String getToDate()                           { return toDate; }
    public void   setToDate(String v)                   { this.toDate = v; }

    public BigDecimal getOpeningBalance()               { return openingBalance; }
    public void       setOpeningBalance(BigDecimal v)   { this.openingBalance = v; }

    public BigDecimal getClosingBalance()               { return closingBalance; }
    public void       setClosingBalance(BigDecimal v)   { this.closingBalance = v; }

    public List<AccountTransaction> getTransactions()                    { return transactions; }
    public void setTransactions(List<AccountTransaction> transactions)   { this.transactions = transactions; }
}
