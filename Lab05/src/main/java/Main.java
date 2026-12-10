import controller.ItemController;
import model.ItemDao;
import view.MainForm;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ItemDao dao = new ItemDao("jdbc:sqlite:items.db");
            try {
                dao.createTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Nie udało się połączyć z bazą:\n" + ex.getMessage(),
                        "Błąd bazy danych", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new MainForm().show(new ItemController(dao));
        });
    }
}
