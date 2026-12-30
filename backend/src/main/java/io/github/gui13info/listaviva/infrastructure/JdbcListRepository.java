package io.github.gui13info.listaviva.infrastructure;

import java.util.List;
import java.util.UUID;

import io.github.gui13info.listaviva.application.ListRepository;
import io.github.gui13info.listaviva.domain.Item;
import io.github.gui13info.listaviva.domain.ShoppingList;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class JdbcListRepository implements ListRepository {
    private final JdbcClient jdbc;

    JdbcListRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<ShoppingList> findAll() {
        return jdbc.sql("SELECT id, name FROM listaviva.shopping_lists ORDER BY creation_order")
                .query(ShoppingList.class).list();
    }

    @Override
    public void insert(ShoppingList list) {
        jdbc.sql("INSERT INTO listaviva.shopping_lists (id, name) VALUES (?, ?)")
                .params(list.id(), list.name()).update();
    }

    @Override
    public boolean exists(UUID listId) {
        return jdbc.sql("SELECT EXISTS (SELECT 1 FROM listaviva.shopping_lists WHERE id = ?)")
                .param(listId).query(Boolean.class).single();
    }

    @Override
    public List<Item> findItems(UUID listId) {
        return jdbc.sql("""
                SELECT id, name, quantity, unit FROM listaviva.items
                WHERE list_id = ? ORDER BY creation_order
                """).param(listId).query(Item.class).list();
    }

    @Override
    public void insertItem(UUID listId, Item item) {
        jdbc.sql("""
                INSERT INTO listaviva.items (id, list_id, name, quantity, unit)
                VALUES (?, ?, ?, ?, ?)
                """).params(item.id(), listId, item.name(), item.quantity(), item.unit()).update();
    }

    @Override
    public boolean updateItem(UUID listId, Item item) {
        return jdbc.sql("""
                UPDATE listaviva.items SET name = ?, quantity = ?, unit = ?
                WHERE list_id = ? AND id = ?
                """).params(item.name(), item.quantity(), item.unit(), listId, item.id()).update() == 1;
    }

    @Override
    public boolean deleteItem(UUID listId, UUID itemId) {
        return jdbc.sql("DELETE FROM listaviva.items WHERE list_id = ? AND id = ?")
                .params(listId, itemId).update() == 1;
    }
}
