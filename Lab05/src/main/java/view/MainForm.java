package view;

import controller.ItemController;
import model.Item;
import model.ItemTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;

public class MainForm {
    private JPanel rootPanel;
    private JTable tableItems;
    private JTextField txtName;
    private JTextField txtPrice;
    private JTextField txtQuantity;
    private JButton btnSave;
    private JButton btnDelete;
    private JButton btnClear;

    private final ItemTableModel tableModel = new ItemTableModel();
    private ItemController controller;
    private Integer selectedId;

    public void show(ItemController controller) {
        this.controller = controller;

        JFrame frame = new JFrame("Magazyn");
        frame.setContentPane(rootPanel);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.getRootPane().setDefaultButton(btnSave);

        initTable();
        initActions();
        refreshTable();

        frame.setSize(600, 450);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        txtName.requestFocusInWindow();
    }

    private void initTable() {
        tableItems.setModel(tableModel);
        tableItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableItems.setAutoCreateRowSorter(true);
        tableItems.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, null);
        tableItems.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, null);

        tableItems.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onRowSelected();
            }
        });
    }

    private void initActions() {
        btnSave.addActionListener(e -> onSave());
        btnDelete.addActionListener(e -> onDelete());
        btnClear.addActionListener(e -> clearForm());
        btnDelete.setEnabled(false);

        rootPanel.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearForm");
        rootPanel.getActionMap().put("clearForm", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearForm();
            }
        });
    }

    private void refreshTable() {
        try {
            tableModel.setItems(controller.getItems());
        } catch (Exception ex) {
            showError("Nie udało się wczytać danych z bazy:\n" + ex.getMessage());
        }
    }

    private void onRowSelected() {
        int viewRow = tableItems.getSelectedRow();
        if (viewRow < 0) {
            btnDelete.setEnabled(false);
            return;
        }
        Item item = tableModel.getItemAt(tableItems.convertRowIndexToModel(viewRow));
        selectedId = item.getId();
        txtName.setText(item.getName());
        txtPrice.setText(String.valueOf(item.getPrice()));
        txtQuantity.setText(String.valueOf(item.getQuantity()));
        btnDelete.setEnabled(true);
        txtName.requestFocusInWindow();
    }

    private void onSave() {
        String name = txtName.getText();
        String price = txtPrice.getText();
        String quantity = txtQuantity.getText();

        List<String> errors = controller.validate(name, price, quantity);
        if (!errors.isEmpty()) {
            JOptionPane.showMessageDialog(rootPanel,
                    "Popraw błędy formularza:\n• " + String.join("\n• ", errors),
                    "Błąd walidacji", JOptionPane.WARNING_MESSAGE);
            txtName.requestFocusInWindow();
            return;
        }

        try {
            controller.save(selectedId, name, price, quantity);
        } catch (Exception ex) {
            showError("Nie udało się zapisać danych:\n" + ex.getMessage());
            return;
        }
        refreshTable();
        clearForm();
        showInfo("Dane zostały zapisane.");
    }

    private void onDelete() {
        int choice = JOptionPane.showConfirmDialog(rootPanel,
                "Czy na pewno chcesz usunąć wybrany rekord?",
                "Potwierdzenie usunięcia",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            controller.delete(selectedId);
        } catch (Exception ex) {
            showError("Nie udało się usunąć rekordu:\n" + ex.getMessage());
            return;
        }
        refreshTable();
        clearForm();
        showInfo("Rekord został usunięty.");
    }

    private void clearForm() {
        selectedId = null;
        txtName.setText("");
        txtPrice.setText("");
        txtQuantity.setText("");
        tableItems.clearSelection();
        btnDelete.setEnabled(false);
        txtName.requestFocusInWindow();
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(rootPanel, message, "Sukces", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(rootPanel, message, "Błąd bazy danych", JOptionPane.ERROR_MESSAGE);
    }
}
