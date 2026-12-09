/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ivstudio.unihelper.model;


import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author Nohemi Tocagon, IV Studio, @ESPE
 */

public class TaskPdfExporter {

    private static final Color HEADER_BLUE = new Color(41, 128, 185);
    
    public void exportTasksToPdf(
            File targetFile,
            String studentName,
            List<String> headers,
            List<List<String>> rows
    ) throws DocumentException, IOException {

        File normalizedFile = ensurePdfExtension(targetFile);
        Document document = new Document();

        try (FileOutputStream fos = new FileOutputStream(normalizedFile)) {
            PdfWriter writer = PdfWriter.getInstance(document, fos);
            document.open();

            addHeader(document, studentName);
            addTasksTable(document, headers, rows);

            document.close();
            writer.close();
        }
    }

    public File ensurePdfExtension(File file) {
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            return new File(file.getAbsolutePath() + ".pdf");
        }
        return file;
    }

    private void addHeader(Document document, String studentName) throws DocumentException {
        Font titleFont = new Font(Font.HELVETICA, 18, Font.BOLD);
        Font subFont = new Font(Font.HELVETICA, 11, Font.NORMAL);

        Paragraph title = new Paragraph("Uni Helper - Tasks Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        String safeStudent = (studentName != null && !studentName.isBlank()) ? studentName : "Unknown";
        Paragraph userInfo = new Paragraph(
                "Student: " + safeStudent + "   |   Date: " + LocalDate.now(),
                subFont
        );
        userInfo.setAlignment(Element.ALIGN_CENTER);
        userInfo.setSpacingAfter(20);
        document.add(userInfo);
    }

    private void addTasksTable(
            Document document,
            List<String> headers,
            List<List<String>> rows
    ) throws DocumentException {

        int colCount = headers.size();
        PdfPTable pdfTable = new PdfPTable(colCount);
        pdfTable.setWidthPercentage(100);

        Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD, Color.WHITE);
        for (String headerText : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(headerText, headerFont));
            cell.setBackgroundColor(HEADER_BLUE);
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            cell.setPadding(6);
            pdfTable.addCell(cell);
        }

        Font bodyFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
        for (List<String> rowData : rows) {
            for (int col = 0; col < colCount; col++) {
                String value = (col < rowData.size() && rowData.get(col) != null)
                        ? rowData.get(col)
                        : "";
                PdfPCell cell = new PdfPCell(new Phrase(value, bodyFont));
                cell.setPadding(5);
                pdfTable.addCell(cell);
            }
        }

        document.add(pdfTable);
    }
}