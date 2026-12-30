package io.github.gui13info.listaviva.application;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import io.github.gui13info.listaviva.domain.Item;
import io.github.gui13info.listaviva.domain.ShoppingList;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ListService {
    private final ListRepository repository;

    public ListService(ListRepository repository) {
        this.repository = repository;
    }

    public List<ShoppingList> lists() {
        return repository.findAll();
    }

    @Transactional
    public ShoppingList create(String name) {
        var list = new ShoppingList(UUID.randomUUID(), name);
        repository.insert(list);
        return list;
    }

    public List<Item> items(UUID listId) {
        requireList(listId);
        return repository.findItems(listId);
    }

    @Transactional
    public Item addItem(UUID listId, String name, BigDecimal quantity, String unit) {
        var item = new Item(UUID.randomUUID(), name, quantity, unit);
        requireList(listId);
        repository.insertItem(listId, item);
        return item;
    }

    @Transactional
    public Item updateItem(UUID listId, UUID itemId, String name, BigDecimal quantity, String unit) {
        var item = new Item(itemId, name, quantity, unit);
        if (!repository.updateItem(listId, item)) {
            throw new ItemNotFoundException();
        }
        return item;
    }

    @Transactional
    public void deleteItem(UUID listId, UUID itemId) {
        if (!repository.deleteItem(listId, itemId)) {
            throw new ItemNotFoundException();
        }
    }

    public static class ItemNotFoundException extends RuntimeException {}

    private void requireList(UUID listId) {
        if (!repository.exists(listId)) {
            throw new ListNotFoundException();
        }
    }

    public static class ListNotFoundException extends RuntimeException {}
}
