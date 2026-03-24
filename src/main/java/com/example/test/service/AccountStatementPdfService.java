package com.example.test.service;

import com.example.test.model.AccountStatement;
import com.example.test.model.AccountTransaction;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.view.document.AbstractPdfView;

import java.awt.Color;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Component("accountStatementPdfService")
public class AccountStatementPdfService extends AbstractPdfView {

    private static final Logger LOG = LoggerFactory.getLogger(AccountStatementPdfService.class);

    // ── Colors ────────────────────────────────────────────────────────────
    private static final Color NAVY       = new Color(0, 51, 102);
    private static final Color GOLD       = new Color(180, 130, 0);
    private static final Color LIGHT_BLUE = new Color(220, 232, 246);
    private static final Color LIGHT_GREY = new Color(245, 245, 245);
    private static final Color BLUE_REF   = new Color(0, 102, 204);
    private static final Color RED_AMT    = new Color(180, 0, 0);
    private static final Color GREEN_AMT  = new Color(0, 128, 0);
    private static final Color BORDER     = new Color(200, 200, 200);

    private static final DecimalFormat NUM = new DecimalFormat("#,##0.00");

    // ── Fonts ─────────────────────────────────────────────────────────────
    // ── Fonts ─────────────────────────────────────────────────────────────
    private static final String FONT_PATH = "/fonts/NotoSansLao-Regular.ttf";
    private static String LAO_FONT = FontFactory.HELVETICA;
    private static boolean USE_IDENTITY_H = false;

    static {
        try {
            // 1. Try to load from classpath resources
            java.net.URL fontUrl = AccountStatementPdfService.class.getResource(FONT_PATH);
            if (fontUrl != null) {
                FontFactory.register(fontUrl.toString(), "NotoSansLao");
                LAO_FONT = "NotoSansLao";
                USE_IDENTITY_H = true;
                LOG.info("Registered Lao font from resources: {}", LAO_FONT);
            } else {
                // 2. Try to find a system font as backup (Windows common)
                String[] systemFonts = {
                    "C:/Windows/Fonts/LeelawUI.ttf",
                    "C:/Windows/Fonts/DokChampa.ttf",
                    "C:/Windows/Fonts/Lao UI.ttf"
                };
                for (String path : systemFonts) {
                    java.io.File f = new java.io.File(path);
                    if (f.exists()) {
                        FontFactory.register(path, "SystemLao");
                        LAO_FONT = "SystemLao";
                        USE_IDENTITY_H = true;
                        LOG.info("Registered Lao font from system: {}", path);
                        break;
                    }
                }
            }
            
            if (!USE_IDENTITY_H) {
                LOG.warn("Lao font not found. Lao characters will NOT render correctly. Fallback to Helvetica.");
            }
        } catch (Exception e) {
            LOG.error("Error initializing fonts", e);
        }
    }

    private static Font getLaoFont(float size, int style, Color color) {
        if (USE_IDENTITY_H) {
            return FontFactory.getFont(LAO_FONT, BaseFont.IDENTITY_H, BaseFont.EMBEDDED, size, style, color);
        } else {
            // Standard fonts (Helvetica) DO NOT support Identity-H. Use WINANSI or other standard encoding.
            return FontFactory.getFont(LAO_FONT, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED, size, style, color);
        }
    }

    private static final Font F_BANK  = getLaoFont(14, Font.BOLD,    NAVY);
    private static final Font F_TAG   = getLaoFont(8,  Font.ITALIC,  GOLD);
    private static final Font F_STMTL = getLaoFont(12, Font.BOLD,    NAVY);
    private static final Font F_STMTE = getLaoFont(10, Font.BOLD,    NAVY);
    private static final Font F_LBL   = getLaoFont(8,  Font.BOLD,    NAVY);
    private static final Font F_VAL   = getLaoFont(8,  Font.NORMAL,  Color.BLACK);
    private static final Font F_VBOLD = getLaoFont(8,  Font.BOLD,    Color.BLACK);
    private static final Font F_TH    = getLaoFont(8,  Font.BOLD,    Color.WHITE);
    private static final Font F_TH_S  = getLaoFont(7,  Font.BOLD,    new Color(200, 224, 255));
    private static final Font F_TD    = getLaoFont(8,  Font.NORMAL,  Color.BLACK);
    private static final Font F_TDB   = getLaoFont(8,  Font.BOLD,    Color.BLACK);
    private static final Font F_REF   = getLaoFont(8,  Font.NORMAL,  BLUE_REF);
    private static final Font F_RED   = getLaoFont(8,  Font.BOLD,    RED_AMT);
    private static final Font F_GRN   = getLaoFont(8,  Font.BOLD,    GREEN_AMT);
    private static final Font F_FTR   = getLaoFont(7,  Font.NORMAL,  new Color(80, 80, 80));
    private static final Font F_FTRB  = getLaoFont(7,  Font.BOLD,    new Color(60, 60, 60));

    // Logo path on classpath
    private static final String LOGO_RESOURCE = "/static/image.png";

    // ─────────────────────────────────────────────────────────────────────
    @Override
    protected void buildPdfDocument(Map<String, Object> model,
                                    Document document,
                                    PdfWriter writer,
                                    HttpServletRequest request,
                                    HttpServletResponse response) throws Exception {

        AccountStatement acct = (AccountStatement) model.get("account");

        @SuppressWarnings("unchecked")
        List<AccountTransaction> txns = (List<AccountTransaction>) model.get("transactions");

        // ── Page size & margins ───────────────────────────────────────────
        document.setPageSize(PageSize.A4);
        document.setMargins(36, 36, 36, 50);
        document.open();

        // ── Filename ──────────────────────────────────────────────────────
        String today = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
        response.setHeader("Content-Disposition",
                "attachment; filename=\"account-statement-"
                        + acct.getAccountNumber() + "-" + today + ".pdf\"");

        // ── Sections ──────────────────────────────────────────────────────
        addHeader(document, acct);
        addHRule(document, Color.BLACK, 1.5f); // Thicker line under header
        addAccountInfo(document, acct);
        document.add(Chunk.NEWLINE);
        addTransactionTable(document, txns,
                acct.getOpeningBalance(), acct.getClosingBalance());
        addFooter(document);

        LOG.info("Account statement PDF generated for account: {}", acct.getAccountNumber());
    }

    // ══════════════════════════════════════════════════════════════════════
    //  HEADER
    // ══════════════════════════════════════════════════════════════════════
    private void addHeader(Document doc, AccountStatement acct) throws Exception {
        PdfPTable hdr = new PdfPTable(2);
        hdr.setWidthPercentage(100);
        hdr.setWidths(new float[]{40, 60});
        hdr.setSpacingAfter(2f);

        PdfPCell left = new PdfPCell();
        left.setBorder(Rectangle.NO_BORDER);
        try {
            Image logo = Image.getInstance(getClass().getResourceAsStream(LOGO_RESOURCE).readAllBytes());
            logo.scaleToFit(140, 60);
            left.addElement(logo);
        } catch (Exception e) {
            left.addElement(new Paragraph("Lao Bank Ltd.", F_BANK));
        }
        hdr.addCell(left);

        PdfPCell right = new PdfPCell();
        right.setBorder(Rectangle.NO_BORDER);
        right.setVerticalAlignment(Element.ALIGN_BOTTOM);
        Paragraph lao = new Paragraph("ໃບສົມດຸນການບັນຊີ", F_STMTL);
        lao.setAlignment(Element.ALIGN_RIGHT);
        right.addElement(lao);

        PdfPTable rule = new PdfPTable(1);
        rule.setWidthPercentage(100);
        PdfPCell rc = new PdfPCell(new Phrase("ACCOUNT STATEMENT", F_STMTE));
        rc.setBorder(Rectangle.TOP);
        rc.setBorderWidthTop(1.2f);
        rc.setHorizontalAlignment(Element.ALIGN_RIGHT);
        rc.setPaddingTop(1f);
        rule.addCell(rc);
        right.addElement(rule);

        hdr.addCell(right);
        doc.add(hdr);
        addHRule(doc, Color.BLACK, 1.5f);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  ACCOUNT INFO
    // ══════════════════════════════════════════════════════════════════════
    private void addAccountInfo(Document doc, AccountStatement acct) throws DocumentException {
        PdfPTable info = new PdfPTable(2);
        info.setWidthPercentage(100);
        info.setWidths(new float[]{60, 40});
        info.setSpacingBefore(3f);

        addInfo(info, "ຊື່ບັນຊີ / Account Name :", "", Element.ALIGN_LEFT);
        addInfo(info, "ເລກບັນຊີ / Account Number :" + acct.getAccountNumber(), "", Element.ALIGN_RIGHT);
        addInfo(info, "           " + acct.getAccountName(), "", Element.ALIGN_LEFT);
        addInfo(info, "ສະກຸນເງິນ / Currency :" + acct.getCurrency(), "", Element.ALIGN_RIGHT);
        addInfo(info, "ທີ່ຢູ່ / Address : , ,", "", Element.ALIGN_LEFT);
        addInfo(info, "ໄລຍະເວລາ / Statement Period :" + acct.getFromDate() + " to " + acct.getToDate(), "", Element.ALIGN_RIGHT);

        PdfPCell addr = new PdfPCell(new Phrase(acct.getAddress(), F_VBOLD));
        addr.setColspan(2);
        addr.setHorizontalAlignment(Element.ALIGN_CENTER);
        addr.setBorder(Rectangle.NO_BORDER);
        addr.setPaddingBottom(5f);
        info.addCell(addr);
        doc.add(info);
    }

    private void addInfo(PdfPTable t, String txt, String val, int alg) {
        Phrase p = new Phrase(txt, F_LBL);
        if (val != null && !val.isEmpty()) p.add(new Chunk(" " + val, F_VAL));
        PdfPCell c = new PdfPCell(p);
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(alg);
        c.setPaddingBottom(0.5f);
        t.addCell(c);
    }

    // ══════════════════════════════════════════════════════════════════════
    //  TRANSACTION TABLE
    // ══════════════════════════════════════════════════════════════════════
    private void addTransactionTable(Document doc, List<AccountTransaction> txns, BigDecimal open, BigDecimal close) throws DocumentException {
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{10, 25, 20, 12, 18, 15});
        table.setSpacingBefore(5f);
        table.setHeaderRows(1);

        String[] lao = {"ວັນທີ", "ລາຍການ", "ອ້າງອີງທາງປະຕິບັດການ", "ວັນປະສິດທິພາບ", "ມູນຄ່າຈຳນວນເງິນຝາກຖອນ", "ຍອດເຫຼືອ"};
        String[] eng = {"POST DATE", "DESCRIPTION", "TRANS. REF. NO", "VALUE DATE", "DEPOSIT/WITHDRAWAL", "BALANCE"};

        for (int i = 0; i < 6; i++) {
            PdfPCell th = new PdfPCell();
            th.setPadding(4f);
            th.setBorderColor(Color.LIGHT_GRAY);
            Paragraph p = new Paragraph();
            p.add(new Chunk(lao[i], F_TDB));
            p.add(Chunk.NEWLINE);
            p.add(new Chunk(eng[i], F_FTRB));
            p.setAlignment(Element.ALIGN_CENTER);
            th.addElement(p);
            table.addCell(th);
        }

        for (AccountTransaction tx : txns) {
            table.addCell(cell(tx.getPostDate(), Element.ALIGN_LEFT, Rectangle.LEFT|Rectangle.RIGHT));
            table.addCell(descCell(tx.getDescription(), Rectangle.LEFT|Rectangle.RIGHT));
            table.addCell(cell(tx.getTransRefNo(), Element.ALIGN_CENTER, Rectangle.LEFT|Rectangle.RIGHT));
            table.addCell(cell(tx.getValueDate(), Element.ALIGN_CENTER, Rectangle.LEFT|Rectangle.RIGHT));
            table.addCell(cell(NUM.format(tx.getAmount()), Element.ALIGN_RIGHT, Rectangle.LEFT|Rectangle.RIGHT));
            table.addCell(cell(NUM.format(tx.getBalance()), Element.ALIGN_RIGHT, Rectangle.LEFT|Rectangle.RIGHT));
        }

        table.addCell(cell("", 0, Rectangle.LEFT|Rectangle.RIGHT|Rectangle.BOTTOM));
        table.addCell(cell("Balance at Period End", Element.ALIGN_LEFT, Rectangle.LEFT|Rectangle.RIGHT|Rectangle.BOTTOM));
        table.addCell(cell("", 0, Rectangle.LEFT|Rectangle.RIGHT|Rectangle.BOTTOM));
        table.addCell(cell("", 0, Rectangle.LEFT|Rectangle.RIGHT|Rectangle.BOTTOM));
        table.addCell(cell("", 0, Rectangle.LEFT|Rectangle.RIGHT|Rectangle.BOTTOM));
        BigDecimal finalBal = close != null ? close : (txns.isEmpty() ? BigDecimal.ZERO : txns.get(txns.size()-1).getBalance());
        table.addCell(cell(NUM.format(finalBal), Element.ALIGN_RIGHT, Rectangle.LEFT|Rectangle.RIGHT|Rectangle.BOTTOM));

        doc.add(table);
    }

    private PdfPCell cell(String txt, int alg, int brd) {
        PdfPCell c = new PdfPCell(new Phrase(txt == null ? "" : txt, F_TD));
        c.setPadding(4f);
        c.setHorizontalAlignment(alg);
        c.setBorder(brd);
        c.setBorderColor(Color.LIGHT_GRAY);
        return c;
    }

    private PdfPCell descCell(String txt, int brd) {
        PdfPCell c = new PdfPCell();
        c.setPadding(4f);
        c.setBorder(brd);
        c.setBorderColor(Color.LIGHT_GRAY);
        if (txt != null) {
            for (String s : txt.split("\n")) c.addElement(new Paragraph(s, F_TD));
        }
        return c;
    }

    private void addHRule(Document doc, Color col, float w) throws DocumentException {
        PdfPTable r = new PdfPTable(1);
        r.setWidthPercentage(100);
        PdfPCell c = new PdfPCell(new Phrase(" "));
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColorBottom(col);
        c.setBorderWidthBottom(w);
        c.setPadding(0.5f);
        r.addCell(c);
        r.setSpacingAfter(4f);
        doc.add(r);
    }

    private void addFooter(Document doc) throws DocumentException {
        doc.add(new Paragraph(" ", F_FTR));
        addHRule(doc, Color.BLACK, 0.5f);
        Paragraph p = new Paragraph("This is a computer generated statement, no authorized signature(s) is required.", F_FTRB);
        p.setAlignment(Element.ALIGN_CENTER);
        doc.add(p);
    }
}
