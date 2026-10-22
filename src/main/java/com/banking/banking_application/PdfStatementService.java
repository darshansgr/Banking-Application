package com.banking.banking_application;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.TextLayout;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

import de.rototor.pdfbox.graphics2d.PdfBoxGraphics2D;

@Service
public class PdfStatementService {

    private final TransactionHistoryRepository repository;
    private final MessageSource messageSource;

    public PdfStatementService(TransactionHistoryRepository repository,
                               MessageSource messageSource) {
        this.repository = repository;
        this.messageSource = messageSource;
    }

    public byte[] generatePdf(int userId, String lang) throws IOException {
        Locale locale = Locale.forLanguageTag(
                lang == null || lang.isBlank() ? "en" : lang);

        List<TransactionHistory> transactions =
                repository.findByUserIdOrderByCreatedAtDesc(userId);

        PDDocument document = new PDDocument();
        InputStream input = null;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            input = getClass().getResourceAsStream(
                    "/fonts/NotoSansKannada-Regular.ttf");

            if (input == null) {
                throw new IOException("Kannada font not found");
            }

            Font baseFont;
            try {
                baseFont = Font.createFont(Font.TRUETYPE_FONT, input);
            } catch (java.awt.FontFormatException e) {
                throw new IOException("Invalid Kannada font", e);
            } finally {
                input.close();
            }

            Font titleFont = baseFont.deriveFont(Font.PLAIN, 18f);
            Font headerFont = baseFont.deriveFont(Font.BOLD, 11f);
            Font textFont = baseFont.deriveFont(Font.PLAIN, 10f);

            String[] headers = {
                    message("excel.type", locale),
                    message("excel.amount", locale),
                    message("excel.balance", locale),
                    message("excel.dateTime", locale)
            };

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm", locale);

            int index = 0;

            do {
                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);

                PdfBoxGraphics2D graphics =
                        new PdfBoxGraphics2D(document, 595, 842);

                Graphics2D g = graphics;

                g.setColor(java.awt.Color.WHITE);
                g.fillRect(0, 0, 595, 842);

                g.setColor(java.awt.Color.BLACK);
                g.setRenderingHint(
                        RenderingHints.KEY_TEXT_ANTIALIASING,
                        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                drawText(g, message("pdf.statementTitle", locale),
                        titleFont, 40, 45);

                int[] x = {40, 190, 300, 410};
                int y = 90;

                for (int i = 0; i < headers.length; i++) {
                    drawText(g, headers[i], headerFont, x[i], y);
                }

                g.drawLine(40, y + 8, 555, y + 8);
                y += 30;

                while (index < transactions.size() && y < 800) {
                    TransactionHistory transaction = transactions.get(index++);

                    String type = transaction.getType();

                    if ("DEPOSIT".equalsIgnoreCase(type)) {
                        type = message("transaction.deposit", locale);
                    } else if ("WITHDRAW".equalsIgnoreCase(type)
                            || "WITHDRAWAL".equalsIgnoreCase(type)) {
                        type = message("transaction.withdraw", locale);
                    }

                    String date = transaction.getCreatedAt() == null
                            ? message("common.notAvailable", locale)
                            : transaction.getCreatedAt().format(formatter);

                    String[] row = {
                            type == null ? "" : type,
                            String.format(Locale.US, "%.2f",
                                    transaction.getAmount()),
                            String.format(Locale.US, "%.2f",
                                    transaction.getBalance()),
                            date
                    };

                    for (int i = 0; i < row.length; i++) {
                        drawText(g, row[i], textFont, x[i], y);
                    }

                    g.drawLine(40, y + 8, 555, y + 8);
                    y += 30;
                }

                g.dispose();

                PDFormXObject form = graphics.getXFormObject();

                PDPageContentStream content =
                        new PDPageContentStream(document, page);
                try {
                    content.drawForm(form);
                } finally {
                    content.close();
                }

            } while (index < transactions.size());

            document.save(output); 
            return output.toByteArray();

        } finally {
            document.close();
            output.close();
        }
    }

    private void drawText(Graphics2D g, String text, Font font,
                          float x, float y) {
        if (text == null) {
            return;
        }

        g.setFont(font);
        new TextLayout(text, font, g.getFontRenderContext()).draw(g, x, y);
    }

    private String message(String key, Locale locale) {
        return messageSource.getMessage(key, null, key, locale);
    }
}