package model;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ItemTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "Nazwa", "Cena [zł]", "Ilość"};
    private List<Item> items = new ArrayList<>();

    public void setItems(List<Item> items) {
        this.items = items;
        fireTableDataChanged();
    }

    public Item getItemAt(int row) {
        return items.get(row);
    }

    @Override
    public int getRowCount() {
        return items.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0, 3 -> Integer.class;
            case 2 -> Double.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        Item item = items.get(row);
        return switch (column) {
            case 0 -> item.getId();
            case 1 -> item.getName();
            case 2 -> item.getPrice();
            case 3 -> item.getQuantity();
            default -> null;
        };
    }
}
