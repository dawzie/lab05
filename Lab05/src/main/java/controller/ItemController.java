package controller;

import model.Item;
import model.ItemDao;

import java.sql.SQLException;
import java.util.List;

public class ItemController {
    private final ItemDao dao;

    public ItemController(ItemDao dao) {
        this.dao = dao;
    }

    public List<Item> getItems() throws SQLException {
        return dao.findAll();
    }

    public List<String> validate(String name, String price, String quantity) {
        return ItemFormValidator.validate(name, price, quantity);
    }

    public void save(Integer id, String name, String price, String quantity) throws SQLException {
        Item item = new Item(id, name.trim(), ItemFormValidator.parsePrice(price),
                Integer.parseInt(quantity.trim()));
        if (id == null) {
            dao.insert(item);
        } else {
            dao.update(item);
        }
    }

    public void delete(int id) throws SQLException {
        dao.delete(id);
    }
}
