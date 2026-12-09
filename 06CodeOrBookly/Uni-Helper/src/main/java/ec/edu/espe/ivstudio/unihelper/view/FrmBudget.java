package ec.edu.espe.ivstudio.unihelper.view;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import ec.edu.espe.ivstudio.unihelper.controller.BudgetController;
import ec.edu.espe.ivstudio.unihelper.model.ScheduleBlock;
import ec.edu.espe.ivstudio.unihelper.model.WeeklyBudget;
import ec.edu.espe.ivstudio.unihelper.model.WeeklySchedule;
import ec.edu.espe.ivstudio.unihelper.utils.UserSession;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class FrmBudget extends JFrame {
    private final WeeklySchedule schedule;
    private final BudgetController budgetController = new BudgetController();

    private final JCheckBox cbSocial = new JCheckBox("Social");
    private final JCheckBox cbRecommended = new JCheckBox("Recommended", true);
    private final JCheckBox cbSave = new JCheckBox("Save");
    private final JTextField txtWeeklyAmount = new JTextField("25.00");
    private final JRadioButton rbPublicBus = new JRadioButton("Public Bus", true);
    private final JRadioButton rbPrivateCar = new JRadioButton("Private Car");
    private final JRadioButton rbAtUniversity = new JRadioButton("At University", true);
    private final JRadioButton rbAtHome = new JRadioButton("At Home");
    private final JTable tblSummary = new JTable();
    private final JLabel lblSummarySentence = new JLabel();

    private final JLabel lblHeader = new JLabel();
    private final JLabel lblActiveDays = new JLabel();

    public FrmBudget(WeeklySchedule schedule) {
        this.schedule = schedule;
        if (schedule.getUsername() == null || schedule.getUsername().trim().isEmpty()
                || "guest".equalsIgnoreCase(schedule.getUsername())) {
            schedule.setUsername(UserSession.getCurrentUsername());
        }
        setTitle("Weekly Budget Manager");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(820, 700);
        setLocationRelativeTo(null);
        buildUi();
        loadExistingBudget();
        updateSummary();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel header = new JPanel(new GridLayout(2, 1));
        lblHeader.setText("Weekly Budget Manager - Week: " + formatWeekRange());
        lblActiveDays.setText("Active Campus Days: " + budgetController.countActiveCampusDays(schedule));
        styleBlack(lblHeader);
        styleBlack(lblActiveDays);
        header.add(lblHeader);
        header.add(lblActiveDays);
        root.add(header, BorderLayout.NORTH);

        JPanel questions = new JPanel(new GridLayout(8, 1, 8, 8));
        questions.setOpaque(false);

        questions.add(makeLabel("Question 1 - Select your Budget Assistant"));
        JPanel assistantPanel = new JPanel();
        assistantPanel.add(cbSocial);
        assistantPanel.add(cbRecommended);
        assistantPanel.add(cbSave);
        makeExclusiveAssistant();
        for (JCheckBox checkBox : new JCheckBox[]{cbSocial, cbRecommended, cbSave}) {
            styleBlack(checkBox);
        }
        questions.add(assistantPanel);

        questions.add(makeLabel("Question 2 - What is your amount for this week?"));
        txtWeeklyAmount.setColumns(8);
        txtWeeklyAmount.setPreferredSize(new Dimension(110, 30));
        txtWeeklyAmount.setMaximumSize(new Dimension(110, 30));
        txtWeeklyAmount.setHorizontalAlignment(JTextField.CENTER);
        JPanel amountPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        amountPanel.add(txtWeeklyAmount);
        questions.add(amountPanel);

        questions.add(makeLabel("Question 3 - Do you use the public bus or private car?"));
        JPanel transport = new JPanel();
        ButtonGroup transportGroup = new ButtonGroup();
        transportGroup.add(rbPublicBus);
        transportGroup.add(rbPrivateCar);
        transport.add(rbPublicBus);
        transport.add(rbPrivateCar);
        styleBlack(rbPublicBus);
        styleBlack(rbPrivateCar);
        questions.add(transport);

        questions.add(makeLabel("Question 4 - Do you eat at the university or at home?"));
        JPanel lunch = new JPanel();
        ButtonGroup lunchGroup = new ButtonGroup();
        lunchGroup.add(rbAtUniversity);
        lunchGroup.add(rbAtHome);
        lunch.add(rbAtUniversity);
        lunch.add(rbAtHome);
        styleBlack(rbAtUniversity);
        styleBlack(rbAtHome);
        questions.add(lunch);

        root.add(questions, BorderLayout.CENTER);

        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{
                    {"Weekly Amount", "Initial budget entered", "$0.00"},
                    {"Transport (Public Bus)", "", "$0.00"},
                    {"Lunch (At Home)", "", "$0.00"},
                    {"Exams", "", "$0.00"},
                    {"Laboratories", "", "$0.00"},
                    {"Budget Assistant", "", "$0.00"},
                    {"Weekly Savings", "Weekly Amount - Total Expenses", "$0.00"}
                },
                new String[]{"Category", "Calculating Detail", "Amount"}) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSummary.setModel(model);
        tblSummary.setRowHeight(25);
        tblSummary.setForeground(Color.BLACK);
        tblSummary.setDefaultRenderer(Object.class, new BlackTableRenderer());
        JScrollPane tableScroll = new JScrollPane(tblSummary);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.add(tableScroll, BorderLayout.CENTER);
        lblSummarySentence.setForeground(Color.BLACK);
        lblSummarySentence.setBorder(BorderFactory.createEmptyBorder(8, 4, 4, 4));
        bottom.add(lblSummarySentence, BorderLayout.NORTH);
        JPanel actions = new JPanel();
        JButton btnSave = blueButton("Save Budget");
        JButton btnExport = blueButton("Export Summary");
        JButton btnReturn = new JButton("Return");
        actions.add(btnSave);
        actions.add(btnExport);
        actions.add(btnReturn);
        bottom.add(actions, BorderLayout.SOUTH);
        root.add(bottom, BorderLayout.SOUTH);

        txtWeeklyAmount.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent event) { updateSummary(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent event) { updateSummary(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent event) { updateSummary(); }
        });
        rbPublicBus.addActionListener(event -> updateSummary());
        rbPrivateCar.addActionListener(event -> updateSummary());
        rbAtUniversity.addActionListener(event -> updateSummary());
        rbAtHome.addActionListener(event -> updateSummary());
        btnSave.addActionListener(event -> saveBudget());
        btnExport.addActionListener(event -> exportSummary());
        btnReturn.addActionListener(event -> {
            new FrmMainMenu().setVisible(true);
            dispose();
        });

        setContentPane(root);
    }

    private JLabel makeLabel(String text) {
        JLabel label = new JLabel(text);
        styleBlack(label);
        return label;
    }

    private void styleBlack(Component component) {
        component.setForeground(Color.BLACK);
        if (component instanceof JLabel label) {
            label.setFont(label.getFont().deriveFont(java.awt.Font.BOLD));
        }
    }

    private JButton blueButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(59, 130, 246));
        button.setForeground(Color.BLACK);
        button.setOpaque(true);
        button.setBorderPainted(false);
        return button;
    }

    private void makeExclusiveAssistant() {
        JCheckBox[] boxes = {cbSocial, cbRecommended, cbSave};
        for (JCheckBox box : boxes) {
            box.addItemListener(event -> {
                if (box.isSelected()) {
                    for (JCheckBox other : boxes) {
                        if (other != box) {
                            other.setSelected(false);
                        }
                    }
                } else if (!cbSocial.isSelected() && !cbRecommended.isSelected()
                        && !cbSave.isSelected()) {
                    cbRecommended.setSelected(true);
                }
                updateSummary();
            });
        }
    }

    private String selectedAssistant() {
        if (cbSocial.isSelected()) return "Social";
        if (cbSave.isSelected()) return "Save";
        return "Recommended";
    }

    private void loadExistingBudget() {
        try {
            WeeklyBudget budget = budgetController.findByWeek(
                    schedule.getUsername(), schedule.getWeekStartDate());
            if (budget == null) return;
            if (budget.getStartingBudget() > 0) {
                txtWeeklyAmount.setText(String.format(java.util.Locale.US,
                        "%.2f", budget.getStartingBudget()));
            }
            rbPublicBus.setSelected("Public Bus".equals(budget.getTransportMode()));
            rbPrivateCar.setSelected("Private Car".equals(budget.getTransportMode()));
            rbAtUniversity.setSelected("At University".equals(budget.getLunchMode()));
            rbAtHome.setSelected("At Home".equals(budget.getLunchMode()));
            cbSocial.setSelected("Social".equals(budget.getBudgetMode()));
            cbRecommended.setSelected("Recommended".equals(budget.getBudgetMode()));
            cbSave.setSelected("Save".equals(budget.getBudgetMode()));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not load the existing budget:\n" + ex.getMessage(),
                    "MongoDB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSummary() {
        if (tblSummary.getModel().getRowCount() == 0) return;
        double amount = parseAmount();
        String assistant = selectedAssistant();
        boolean publicBus = rbPublicBus.isSelected();
        boolean atUniversity = rbAtUniversity.isSelected();
        WeeklyBudget budget = budgetController.calculate(
                schedule, amount, publicBus, atUniversity, assistant);
        int activeDays = budgetController.countActiveCampusDays(schedule);

        DefaultTableModel model = (DefaultTableModel) tblSummary.getModel();
        model.setValueAt(currency(amount), 0, 2);
        model.setValueAt(transportDetail(publicBus, activeDays), 1, 1);
        model.setValueAt("Transport (" + (publicBus ? "Public Bus" : "Private Car") + ")", 1, 0);
        model.setValueAt(negativeCurrency(budget.getTransportCost()), 1, 2);
        model.setValueAt(lunchDetail(atUniversity, activeDays), 2, 1);
        model.setValueAt("Lunch (" + (atUniversity ? "At University" : "At Home") + ")", 2, 0);
        model.setValueAt(currency(budget.getLunchCost()), 2, 2);
        model.setValueAt("$" + String.format(java.util.Locale.US, "%.2f",
                BudgetController.EXAM_DEDUCTION) + " x "
                + budget.getExamCount() + " " + examLabel(budget.getExamCount()), 3, 1);
        model.setValueAt(negativeCurrency(budget.getExamDeduction()), 3, 2);
        model.setValueAt("$" + String.format(java.util.Locale.US, "%.2f",
                BudgetController.LABORATORY_DEDUCTION) + " x "
                + budget.getLaboratoryCount() + " "
                + laboratoryLabel(budget.getLaboratoryCount()), 4, 1);
        model.setValueAt(negativeCurrency(budget.getLaboratoryDeduction()), 4, 2);
        model.setValueAt(assistantDetail(assistant, budget), 5, 1);
        model.setValueAt("Budget Assistant (" + assistant + ")", 5, 0);
        model.setValueAt(assistantAmount(assistant, budget), 5, 2);
        model.setValueAt(currency(budget.getNetRemainingBalance()), 6, 2);
        model.setValueAt("Weekly Savings", 6, 0);
        lblSummarySentence.setText("With " + currency(amount) + " for the week, "
                + "you are left with " + currency(budget.getNetRemainingBalance())
                + " after all expenses.");

        lblActiveDays.setText("Active Campus Days: " + activeDays);
        tblSummary.setForeground(Color.BLACK);
        tblSummary.repaint();
    }

    private double parseAmount() {
        try {
            double amount = Double.parseDouble(txtWeeklyAmount.getText().trim());
            return amount >= 0.0 ? amount : 0.0;
        } catch (NumberFormatException ex) {
            return 0.0;
        }
    }

    private String transportDetail(boolean publicBus, int activeDays) {
        if (publicBus) {
            return "$0.50 x 2 ways ($1.00/day) x " + activeDays + " active days";
        }
        return "$" + String.format(java.util.Locale.US, "%.2f",
                BudgetController.PRIVATE_CAR_DAILY_COST) + "/day x "
                + activeDays + " active days";
    }

    private String lunchDetail(boolean atUniversity, int activeDays) {
        double daily = atUniversity
                ? BudgetController.UNIVERSITY_LUNCH_DAILY_COST
                : BudgetController.HOME_LUNCH_DAILY_COST;
        return "$" + String.format(java.util.Locale.US, "%.2f", daily)
                + "/day x " + activeDays + " active days";
    }

    private String assistantDetail(String assistant, WeeklyBudget budget) {
        if ("Social".equals(assistant)) {
            return "Social Mode: Party entrance / social outing (-$2.50)";
        }
        if ("Save".equals(assistant)) {
            return "Save Mode: No extra social or discretionary expenses";
        }
        return "Recommended Mode: Average party entrance ($2.50) + dessert/snack ($1.50)";
    }

    private String assistantAmount(String assistant, WeeklyBudget budget) {
        if ("Social".equals(assistant)) {
            return "-$" + String.format(java.util.Locale.US, "%.2f",
                    BudgetController.SOCIAL_ASSISTANT_EXPENSE);
        }
        if ("Recommended".equals(assistant)) {
            return "-$" + String.format(java.util.Locale.US, "%.2f",
                    BudgetController.RECOMMENDED_ASSISTANT_EXPENSE);
        }
        if ("Save".equals(assistant)) {
            return "$0.00";
        }
        return "$0.00";
    }

    private void saveBudget() {
        double amount = parseAmount();
        if (amount < 0.0 || txtWeeklyAmount.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid non-negative weekly amount.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            txtWeeklyAmount.requestFocus();
            return;
        }
        try {
            double value = Double.parseDouble(txtWeeklyAmount.getText().trim());
            if (value < 0.0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid non-negative weekly amount.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            txtWeeklyAmount.requestFocus();
            return;
        }

        WeeklyBudget budget = budgetController.calculate(schedule, amount,
                rbPublicBus.isSelected(), rbAtUniversity.isSelected(), selectedAssistant());
        try {
            budgetController.upsert(budget);
            JOptionPane.showMessageDialog(this,
                    "Budget saved successfully.",
                    "Budget Saved", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not save the budget:\n" + ex.getMessage(),
                    "MongoDB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportSummary() {
        Object[] options = {"PDF", "Excel (.xlsx)"};
        int choice = JOptionPane.showOptionDialog(this,
                "Choose an export format:",
                "Export Summary",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);
        if (choice < 0) return;

        JFileChooser chooser = new JFileChooser();
        if (choice == 0) chooser.setSelectedFile(new File("weekly_budget_summary.pdf"));
        else chooser.setSelectedFile(new File("weekly_budget_summary.xlsx"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();

        try {
            if (choice == 0) {
                if (!file.getName().toLowerCase().endsWith(".pdf")) {
                    file = new File(file.getAbsolutePath() + ".pdf");
                }
                exportPdf(file);
            } else {
                if (!file.getName().toLowerCase().endsWith(".xlsx")) {
                    file = new File(file.getAbsolutePath() + ".xlsx");
                }
                exportExcel(file);
            }
            JOptionPane.showMessageDialog(this,
                    "Summary exported to " + file.getAbsolutePath());
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Could not export the summary:\n" + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private String csv(Object value) {
        String text = value == null ? "" : value.toString();
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    private void exportPdf(File file) throws Exception {
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        Font metaFont = new Font(Font.HELVETICA, 10, Font.NORMAL);
        document.add(new Paragraph("Uni-Helper Weekly Report", titleFont));
        document.add(new Paragraph("Student / User: " + reportUsername(), metaFont));
        document.add(new Paragraph("Selected Week Range: " + formatWeekRange(), metaFont));
        document.add(new Paragraph("Generated Date: "
                + java.time.LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE), metaFont));
        document.add(new Paragraph(" "));

        Font headerFont = new Font(Font.HELVETICA, 9, Font.BOLD);
        headerFont.setColor(java.awt.Color.WHITE);
        PdfPTable scheduleTable = new PdfPTable(6);
        scheduleTable.setWidthPercentage(100);
        scheduleTable.setWidths(new float[]{1.35f, 1f, 1f, 1f, 1f, 1f});
        String[] headers = {"Hour / Day", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Paragraph(header, headerFont));
            cell.setBackgroundColor(new java.awt.Color(59, 130, 246));
            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
            scheduleTable.addCell(cell);
        }

        String[] timeBlocks = {
            "07:00 AM - 09:00 AM", "09:00 AM - 11:00 AM",
            "11:00 AM - 01:00 PM", "01:00 PM - 03:00 PM",
            "03:00 PM - 05:00 PM", "05:00 PM - 07:00 PM",
            "07:00 PM - 09:00 PM"
        };
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        for (String timeBlock : timeBlocks) {
            scheduleTable.addCell(timeBlock);
            for (String day : days) {
                ScheduleBlock match = null;
                for (ScheduleBlock block : schedule.getBlocks()) {
                    if (day.equals(block.getDay()) && timeBlock.equals(block.getTimeBlock())) {
                        match = block;
                        break;
                    }
                }
                if (match == null) {
                    scheduleTable.addCell("-");
                } else {
                    scheduleTable.addCell(match.getSubject() + " (" + match.getActivityType()
                            + ") - " + match.getClassroom());
                }
            }
        }
        document.add(scheduleTable);

        document.add(new Paragraph(" "));
        document.add(new Paragraph("Budget Manager Summary",
                new Font(Font.HELVETICA, 13, Font.BOLD)));
        PdfPTable budgetTable = new PdfPTable(3);
        budgetTable.setWidthPercentage(100);
        budgetTable.setWidths(new float[]{1.7f, 3.2f, 1.1f});
        for (String header : new String[]{"Category", "Calculating Detail", "Amount"}) {
            PdfPCell cell = new PdfPCell(new Paragraph(header, headerFont));
            cell.setBackgroundColor(new java.awt.Color(70, 70, 70));
            budgetTable.addCell(cell);
        }
        DefaultTableModel model = (DefaultTableModel) tblSummary.getModel();
        for (int row = 0; row < model.getRowCount(); row++) {
            for (int column = 0; column < 3; column++) {
                PdfPCell cell = new PdfPCell(new Paragraph(
                        model.getValueAt(row, column) == null
                                ? "" : model.getValueAt(row, column).toString(),
                        row == 6 ? new Font(Font.HELVETICA, 9, Font.BOLD)
                                : new Font(Font.HELVETICA, 9)));
                if (row == 6) {
                    cell.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
                }
                budgetTable.addCell(cell);
            }
        }
        document.add(budgetTable);
        document.add(new Paragraph(" "));
        document.add(new Paragraph(lblSummarySentence.getText(),
                new Font(Font.HELVETICA, 10, Font.BOLD)));
        document.close();
    }

    private void exportExcel(File file) throws Exception {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(WorkbookUtil.createSafeSheetName("Weekly Report"));

            XSSFCellStyle titleStyle = (XSSFCellStyle) workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont =
                    workbook.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);

            XSSFCellStyle headerStyle = (XSSFCellStyle) workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font headerFont =
                    workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(org.apache.poi.ss.usermodel.IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(
                    org.apache.poi.ss.usermodel.IndexedColors.ROYAL_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            setCellBorders(headerStyle);

            XSSFCellStyle bodyStyle = (XSSFCellStyle) workbook.createCellStyle();
            setCellBorders(bodyStyle);

            XSSFCellStyle totalStyle = (XSSFCellStyle) workbook.createCellStyle();
            org.apache.poi.ss.usermodel.Font totalFont =
                    workbook.createFont();
            totalFont.setBold(true);
            totalStyle.setFont(totalFont);
            totalStyle.setFillForegroundColor(
                    org.apache.poi.ss.usermodel.IndexedColors.GREY_25_PERCENT.getIndex());
            totalStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setCellBorders(totalStyle);

            int rowIndex = 0;
            rowIndex = addExcelText(sheet, rowIndex, "Uni-Helper Weekly Report", titleStyle);
            rowIndex = addExcelText(sheet, rowIndex,
                    "Student / User: " + reportUsername(), null);
            rowIndex = addExcelText(sheet, rowIndex,
                    "Selected Week Range: " + formatWeekRange(), null);
            rowIndex = addExcelText(sheet, rowIndex,
                    "Generated Date: " + java.time.LocalDate.now().format(
                            DateTimeFormatter.ISO_LOCAL_DATE), null);
            rowIndex++;

            String[] scheduleHeaders = {
                "Hour / Day", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday"
            };
            Row scheduleHeader = sheet.createRow(rowIndex++);
            for (int column = 0; column < scheduleHeaders.length; column++) {
                org.apache.poi.ss.usermodel.Cell cell =
                        scheduleHeader.createCell(column);
                cell.setCellValue(scheduleHeaders[column]);
                cell.setCellStyle(headerStyle);
            }

            String[] timeBlocks = {
                "07:00 AM - 09:00 AM", "09:00 AM - 11:00 AM",
                "11:00 AM - 01:00 PM", "01:00 PM - 03:00 PM",
                "03:00 PM - 05:00 PM", "05:00 PM - 07:00 PM",
                "07:00 PM - 09:00 PM"
            };
            String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
            for (String timeBlock : timeBlocks) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(timeBlock);
                row.getCell(0).setCellStyle(bodyStyle);
                for (int column = 1; column <= 5; column++) {
                    String day = days[column - 1];
                    ScheduleBlock match = null;
                    for (ScheduleBlock block : schedule.getBlocks()) {
                        if (day.equals(block.getDay()) && timeBlock.equals(block.getTimeBlock())) {
                            match = block;
                            break;
                        }
                    }
                    org.apache.poi.ss.usermodel.Cell cell = row.createCell(column);
                    cell.setCellValue(match == null ? "-" : match.getSubject()
                            + " (" + match.getActivityType() + ") - " + match.getClassroom());
                    cell.setCellStyle(bodyStyle);
                }
            }

            rowIndex++;
            Row budgetTitle = sheet.createRow(rowIndex++);
            org.apache.poi.ss.usermodel.Cell title =
                    budgetTitle.createCell(0);
            title.setCellValue("Budget Manager Summary");
            title.setCellStyle(titleStyle);

            Row budgetHeader = sheet.createRow(rowIndex++);
            for (int column = 0; column < 3; column++) {
                String value = column == 0 ? "Category"
                        : column == 1 ? "Calculating Detail" : "Amount";
                org.apache.poi.ss.usermodel.Cell cell =
                        budgetHeader.createCell(column);
                cell.setCellValue(value);
                cell.setCellStyle(headerStyle);
            }
            DefaultTableModel model = (DefaultTableModel) tblSummary.getModel();
            for (int rowNumber = 0; rowNumber < model.getRowCount(); rowNumber++) {
                Row row = sheet.createRow(rowIndex++);
                for (int column = 0; column < 3; column++) {
                    org.apache.poi.ss.usermodel.Cell cell = row.createCell(column);
                    Object value = model.getValueAt(rowNumber, column);
                    cell.setCellValue(value == null ? "" : value.toString());
                    cell.setCellStyle(rowNumber == 6 ? totalStyle : bodyStyle);
                }
            }
            Row summaryRow = sheet.createRow(rowIndex + 1);
            org.apache.poi.ss.usermodel.Cell summaryCell = summaryRow.createCell(0);
            summaryCell.setCellValue(lblSummarySentence.getText());
            for (int column = 0; column < 6; column++) {
                sheet.autoSizeColumn(column);
                if (sheet.getColumnWidth(column) > 12000) {
                    sheet.setColumnWidth(column, 12000);
                }
            }
            try (FileOutputStream output = new FileOutputStream(file)) {
                workbook.write(output);
            }
        }
    }

    private int addExcelText(Sheet sheet, int rowIndex, String text,
            XSSFCellStyle style) {
        Row row = sheet.createRow(rowIndex++);
        org.apache.poi.ss.usermodel.Cell cell = row.createCell(0);
        cell.setCellValue(text);
        if (style != null) cell.setCellStyle(style);
        return rowIndex;
    }

    private void setCellBorders(XSSFCellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
    }

    private String formatWeekRange() {
        LocalDate start = LocalDate.parse(schedule.getWeekStartDate(),
                DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate end = LocalDate.parse(schedule.getWeekEndDate(),
                DateTimeFormatter.ISO_LOCAL_DATE);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy");
        return start.format(formatter) + " - " + end.format(formatter);
    }

    private String reportUsername() {
        String scheduleUser = schedule.getUsername();
        if (scheduleUser != null && !scheduleUser.trim().isEmpty()
                && !"guest".equalsIgnoreCase(scheduleUser.trim())) {
            return scheduleUser.trim();
        }
        return UserSession.getCurrentUsername();
    }

    private String currency(double amount) {
        return String.format(java.util.Locale.US, "$%.2f", amount);
    }

    private String negativeCurrency(double amount) {
        if (amount == 0.0) return "$0.00";
        return "-$" + String.format(java.util.Locale.US, "%.2f", Math.abs(amount));
    }

    private String examLabel(int count) {
        return count == 1 ? "exam" : "exams";
    }

    private String laboratoryLabel(int count) {
        return count == 1 ? "laboratory" : "laboratories";
    }

    private final class BlackTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component component = super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);
            setForeground(Color.BLACK);
            if (row == 6) {
                setFont(getFont().deriveFont(java.awt.Font.BOLD));
            }
            return component;
        }
    }
}
