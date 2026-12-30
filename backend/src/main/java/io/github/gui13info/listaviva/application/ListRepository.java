package io.github.gui13info.listaviva.application;

import java.util.List;
import java.util.UUID;

import io.github.gui13info.listaviva.domain.Item;
import io.github.gui13info.listaviva.domain.ShoppingList;

public interface ListRepository {
    List<ShoppingList> findAll();
    void insert(ShoppingList list);
    boolean exists(UUID listId);
    List<Item> findItems(UUID listId);
    void insertItem(UUID listId, Item item);
    boolean updateItem(UUID listId, Item item);
    boolean deleteItem(UUID listId, UUID itemId);
}
