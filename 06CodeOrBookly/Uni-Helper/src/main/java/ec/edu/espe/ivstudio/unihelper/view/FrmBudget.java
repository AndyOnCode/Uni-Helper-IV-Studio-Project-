package ec.edu.espe.ivstudio.unihelper.view;

import com.toedter.calendar.JDateChooser;
import ec.edu.espe.ivstudio.unihelper.controller.BudgetController;
import ec.edu.espe.ivstudio.unihelper.model.BudgetService;
import ec.edu.espe.ivstudio.unihelper.model.DailyBudget;
import ec.edu.espe.ivstudio.unihelper.model.SpendingTier;
import ec.edu.espe.ivstudio.unihelper.utils.UIUtils;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class FrmBudget extends JFrame {

    private final JDateChooser dtDate = new JDateChooser(new Date(), "yyyy-MM-dd");
    private final JComboBox<SpendingTier> cmbTier = new JComboBox<>(SpendingTier.values());
    private final JCheckBox chkCampus = new JCheckBox("Eat on campus");
    private final JCheckBox chkCar = new JCheckBox("Personal car");
    private final JButton btnCreate = new JButton("Calculate & Save");
    private final JButton btnUpdate = new JButton("Update");
    private final JButton btnDelete = new JButton("Delete");
    private final JButton btnBack = new JButton("Back");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Date", "Profile", "Campus meal", "Transport", "Scheduled activities", "Daily budget"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tblBudgets = new JTable(model);
    private final List<DailyBudget> budgets = new ArrayList<>();
    private BudgetController controller;

    public FrmBudget() {
        buildInterface();
        registerEvents();
        UIUtils.applyTheme(this);
        setLocationRelativeTo(null);
        try {
            controller = new BudgetController();
            loadBudgets();
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void buildInterface() {
        setTitle("Budget Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel lblTitle = new JLabel("Budget Manager", JLabel.CENTER);
        lblTitle.setFont(new Font("Liberation Sans", Font.PLAIN, 36));

        dtDate.setPreferredSize(new Dimension(190, 32));
        JPanel pnlForm = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        pnlForm.add(new JLabel("Date:"));
        pnlForm.add(dtDate);
        pnlForm.add(new JLabel("Profile:"));
        pnlForm.add(cmbTier);
        pnlForm.add(chkCampus);
        pnlForm.add(chkCar);
        chkCampus.setOpaque(false);
        chkCar.setOpaque(false);

        JPanel pnlHeader = new JPanel(new BorderLayout(0, 10));
        pnlHeader.add(lblTitle, BorderLayout.NORTH);
        pnlHeader.add(pnlForm, BorderLayout.CENTER);

        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        pnlButtons.add(btnCreate);
        pnlButtons.add(btnUpdate);
        pnlButtons.add(btnDelete);
        pnlButtons.add(btnBack);

        tblBudgets.setRowHeight(26);
        tblBudgets.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblBudgets.getTableHeader().setReorderingAllowed(false);

        JPanel pnlContent = new JPanel(new BorderLayout(0, 15));
        pnlContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        pnlContent.add(pnlHeader, BorderLayout.NORTH);
        pnlContent.add(new JScrollPane(tblBudgets), BorderLayout.CENTER);
        pnlContent.add(pnlButtons, BorderLayout.SOUTH);
        setContentPane(pnlContent);
        setSize(900, 520);
    }

    private void registerEvents() {
        btnCreate.addActionListener(event -> createBudget());
        btnUpdate.addActionListener(event -> updateBudget());
        btnDelete.addActionListener(event -> deleteBudget());
        btnBack.addActionListener(event -> {
            new FrmMenu().setVisible(true);
            dispose();
        });
        tblBudgets.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedBudget();
            }
        });
    }

    private void loadBudgets() {
        List<DailyBudget> loaded = controller.getBudgets();
        model.setRowCount(0);
        budgets.clear();
        budgets.addAll(loaded);
        for (DailyBudget budget : budgets) {
            model.addRow(new Object[]{
                budget.date(),
                budget.tier(),
                budget.eatAtCampus() ? "Yes" : "No",
                budget.usesPersonalCar() ? "Car" : "Bus",
                budget.activities().isEmpty() ? "None" : String.join(", ", budget.activities()),
                BudgetService.formatCentsToCurrency(budget.totalCents())
            });
        }
    }

    private void createBudget() {
        try {
            DailyBudget budget = controller.createBudget(selectedDate(), selectedTier(),
                    chkCampus.isSelected(), chkCar.isSelected());
            loadBudgets();
            showTotal("Budget saved", budget);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void updateBudget() {
        DailyBudget selected = selectedBudget();
        if (selected == null) {
            return;
        }
        try {
            DailyBudget budget = controller.updateBudget(selected.id(), selectedDate(), selectedTier(),
                    chkCampus.isSelected(), chkCar.isSelected());
            loadBudgets();
            showTotal("Budget updated", budget);
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void deleteBudget() {
        DailyBudget selected = selectedBudget();
        if (selected == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete the budget for " + selected.date() + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.deleteBudget(selected.id());
            loadBudgets();
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void showSelectedBudget() {
        int row = tblBudgets.getSelectedRow();
        if (row < 0) {
            return;
        }
        DailyBudget budget = budgets.get(row);
        dtDate.setDate(Date.from(budget.date().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        cmbTier.setSelectedItem(budget.tier());
        chkCampus.setSelected(budget.eatAtCampus());
        chkCar.setSelected(budget.usesPersonalCar());
    }

    private DailyBudget selectedBudget() {
        int row = tblBudgets.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a budget from the table first.",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return budgets.get(row);
    }

    private LocalDate selectedDate() {
        Date date = dtDate.getDate();
        return date == null ? null : date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private SpendingTier selectedTier() {
        return (SpendingTier) cmbTier.getSelectedItem();
    }

    private void showTotal(String title, DailyBudget budget) {
        JOptionPane.showMessageDialog(this,
                "Budget for " + budget.date() + ": " + BudgetService.formatCentsToCurrency(budget.totalCents()),
                title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(RuntimeException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
