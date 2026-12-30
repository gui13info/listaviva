package io.github.gui13info.listaviva.http;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.github.gui13info.listaviva.application.ListService;
import io.github.gui13info.listaviva.domain.Item;
import io.github.gui13info.listaviva.domain.ShoppingList;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lists")
class ListController {
    private final ListService service;

    ListController(ListService service) {
        this.service = service;
    }

    @GetMapping
    List<ShoppingList> lists() {
        return service.lists();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ShoppingList create(@RequestBody Map<String, Object> body) {
        return service.create(text(body.get("name")));
    }

    @GetMapping("/{id}/items")
    List<Item> items(@PathVariable String id) {
        return service.items(uuid(id));
    }

    @PostMapping("/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    Item addItem(@PathVariable String id, @RequestBody Map<String, Object> body) {
        return service.addItem(uuid(id), text(body.get("name")), quantity(body), text(body.get("unit")));
    }

    @PutMapping("/{listId}/items/{itemId}")
    Item updateItem(@PathVariable String listId, @PathVariable String itemId,
            @RequestBody Map<String, Object> body) {
        return service.updateItem(uuid(listId), uuid(itemId), text(body.get("name")),
                quantity(body), text(body.get("unit")));
    }

    @DeleteMapping("/{listId}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteItem(@PathVariable String listId, @PathVariable String itemId) {
        service.deleteItem(uuid(listId), uuid(itemId));
    }

    private static BigDecimal quantity(Map<String, Object> body) {
        if (!(body.get("quantity") instanceof Number quantity)) {
            throw new IllegalArgumentException();
        }
        return new BigDecimal(quantity.toString());
    }

    private static String text(Object value) {
        if (!(value instanceof String text)) {
            throw new IllegalArgumentException();
        }
        return text;
    }

    private static UUID uuid(String value) {
        UUID id = UUID.fromString(value);
        if (!id.toString().equalsIgnoreCase(value)) {
            throw new IllegalArgumentException();
        }
        return id;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    void invalidInput() {}

    @ExceptionHandler({ListService.ListNotFoundException.class, ListService.ItemNotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    void notFound() {}
}
