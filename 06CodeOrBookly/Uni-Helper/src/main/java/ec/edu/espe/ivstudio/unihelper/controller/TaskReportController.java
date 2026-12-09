/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ec.edu.espe.ivstudio.unihelper.controller;
import ec.edu.espe.ivstudio.unihelper.model.MongoConnection;
import ec.edu.espe.ivstudio.unihelper.model.TaskPdfExporter;

import java.awt.Desktop;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;

/**
 *
 * @author Nohemi Tocagon, IV Studio, @ESPE
 */
public class TaskReportController {
    private final TaskPdfExporter pdfExporter;

    public TaskReportController() {
        this.pdfExporter = new TaskPdfExporter();
    }

    public File exportFromTable(File selectedFile, JTable tbTask) throws Exception {
        File finalFile = pdfExporter.ensurePdfExtension(selectedFile);
        List<String> headers = extractHeaders(tbTask);
        List<List<String>> rows = extractRows(tbTask);
        String currentUser = MongoConnection.currentUser;

        pdfExporter.exportTasksToPdf(finalFile, currentUser, headers, rows);
        return finalFile;
    }

    public void openFileIfSupported(File file) {
        if (file != null && file.exists() && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(file);
            } catch (Exception ignored) {
            }
        }
    }

    private List<String> extractHeaders(JTable table) {
        List<String> headers = new ArrayList<>();
        for (int i = 0; i < table.getColumnCount(); i++) {
            headers.add(table.getColumnName(i));
        }
        return headers;
    }

    private List<List<String>> extractRows(JTable table) {
        List<List<String>> rows = new ArrayList<>();
        for (int row = 0; row < table.getRowCount(); row++) {
            List<String> rowValues = new ArrayList<>();
            for (int col = 0; col < table.getColumnCount(); col++) {
                Object val = table.getValueAt(row, col);
                rowValues.add(val != null ? val.toString() : "");
            }
            rows.add(rowValues);
        }
        return rows;
    }
}
