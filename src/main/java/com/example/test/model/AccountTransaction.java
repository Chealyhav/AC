package com.example.test.model;

import java.math.BigDecimal;

public class AccountTransaction {

    private String postDate;
    private String description;
    private String transRefNo;
    private String valueDate;
    private BigDecimal amount;   // positive = deposit, negative = withdrawal // deposit/withdrawal
    private BigDecimal balance;

    public AccountTransaction() {}

    public AccountTransaction(String postDate, String description, String transRefNo,
                               String valueDate, BigDecimal amount, BigDecimal balance) {
        this.postDate   = postDate;
        this.description = description;
        this.transRefNo = transRefNo;
        this.valueDate  = valueDate;
        this.amount     = amount;
        this.balance    = balance;
    }

    public String getPostDate()               { return postDate; }
    public void setPostDate(String v)         { this.postDate = v; }

    public String getDescription()            { return description; }
    public void setDescription(String v)      { this.description = v; }

    public String getTransRefNo()             { return transRefNo; }
    public void setTransRefNo(String v)       { this.transRefNo = v; }

    public String getValueDate()              { return valueDate; }
    public void setValueDate(String v)        { this.valueDate = v; }

    public BigDecimal getAmount()             { return amount; }
    public void setAmount(BigDecimal v)       { this.amount = v; }

    public BigDecimal getBalance()            { return balance; }
    public void setBalance(BigDecimal v)      { this.balance = v; }
}
