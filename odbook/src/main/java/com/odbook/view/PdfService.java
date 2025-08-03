package com.odbook.view;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.util.HashMap;
import java.util.Map;

@Service
public class PdfService {

    public ByteArrayInputStream generateTicketPdf(String user, String place, String date) throws WriterException {

        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLUE);
            Paragraph title = new Paragraph("ODBOOK - Ticket Booking Confirmation", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));
            document.add(new Paragraph(" "));

            // Ticket Info Table
            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);

            table.addCell(getCell("Name:", Element.ALIGN_LEFT));
            table.addCell(getCell(user, Element.ALIGN_LEFT));

            table.addCell(getCell("Place:", Element.ALIGN_LEFT));
            table.addCell(getCell(place, Element.ALIGN_LEFT));

            table.addCell(getCell("Visit Date:", Element.ALIGN_LEFT));
            table.addCell(getCell(date, Element.ALIGN_LEFT));

            table.addCell(getCell("Status:", Element.ALIGN_LEFT));
            table.addCell(getCell("Confirmed", Element.ALIGN_LEFT));

            document.add(table);
            document.add(new Paragraph(" "));

            // QR Code
            String qrContent = "Name: " + user + ", Place: " + place + ", Date: " + date;
            Image qrImage = Image.getInstance(generateQRCodeImage(qrContent));
            qrImage.scaleAbsolute(120, 120);
            qrImage.setAlignment(Image.ALIGN_CENTER);
            document.add(qrImage);

            document.add(new Paragraph(" "));
            Paragraph note = new Paragraph("Please carry this ticket with valid ID proof during your visit.");
            note.setAlignment(Element.ALIGN_CENTER);
            document.add(note);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private PdfPCell getCell(String text, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setPadding(8);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    private byte[] generateQRCodeImage(String text) throws Exception {
        int width = 150;
        int height = 150;

        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.MARGIN, 1);
        BitMatrix bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, width, height, hints);

        BufferedImage bufferedImage = MatrixToImageWriter.toBufferedImage(bitMatrix);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bufferedImage, "png", baos);

        return baos.toByteArray();
    }
}
