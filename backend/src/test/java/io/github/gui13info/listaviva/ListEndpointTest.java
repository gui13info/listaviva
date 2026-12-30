package io.github.gui13info.listaviva;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import io.github.gui13info.listaviva.domain.Item;
import io.github.gui13info.listaviva.domain.ShoppingList;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;

class ListEndpointTest extends PostgresHttpTest {
    private static final String LISTS = "/api/lists";
    private static final String ITEM = """
            {"name":" Café ","quantity":1.125,"unit":" kg "}
            """;

    private static final String UPDATE = """
            {"name":" Arroz ","quantity":2.5,"unit":" g "}
            """;

    @Autowired JdbcClient jdbc;
    @Autowired ObjectMapper json;

    @Test
    void createsAndReadsDuplicateNamesInOrderAndIsolatesLists() throws Exception {
        ShoppingList first = createList();
        ShoppingList second = createList();
        assertThat(first.id()).isNotNull().isNotEqualTo(second.id());
        assertThat(first.name()).isEqualTo("Mercado");
        assertThat(second.name()).isEqualTo(first.name());
        assertThat(read(LISTS, ShoppingList[].class)).endsWith(first, second);
        assertThat(jdbc.sql("SELECT name FROM shopping_lists WHERE id = ?")
                .param(first.id()).query(String.class).single()).isEqualTo("Mercado");

        String path = items(first.id());
        Item a = createItem(path);
        Item b = createItem(path);
        assertThat(a.id()).isNotNull().isNotEqualTo(b.id());
        assertThat(a).isEqualTo(new Item(a.id(), "Café", new BigDecimal("1.125"), "kg"));
        assertThat(read(path, Item[].class)).containsExactly(a, b);
        assertThat(read(items(second.id()), Item[].class)).isEmpty();
        assertThat(storedItems(first.id())).containsExactly(a, b);
    }

    @Test
    void rejectsInvalidRequestsAndMissingListsWithoutWriting() throws Exception {
        UUID listId = createList().id();
        String path = items(listId);
        Item saved = createItem(path);
        int listsBefore = jdbc.sql("SELECT count(*) FROM shopping_lists").query(Integer.class).single();
        int itemsBefore = jdbc.sql("SELECT count(*) FROM items").query(Integer.class).single();
        for (String body : List.of("{", "{}", "{\"name\":42}", "{\"name\":\"  \"}",
                "{\"name\":\"" + "x".repeat(121) + "\"}")) {
            assertThat(post(LISTS, body).statusCode()).as(body).isEqualTo(400);
        }
        for (String body : List.of("{}", ITEM.replace("Café", ""), ITEM.replace("kg", ""),
                ITEM.replace("kg", "x".repeat(21)), ITEM.replace("1.125", "null"),
                ITEM.replace("1.125", "\"1\""), ITEM.replace("1.125", "0"),
                ITEM.replace("1.125", "-1"), ITEM.replace("1.125", "1.00000000000000001"),
                ITEM.replace("1.125", "1000000000"))) {
            assertThat(post(path, body).statusCode()).as(body).isEqualTo(400);
            assertThat(put(path + "/" + saved.id(), body).statusCode()).as(body).isEqualTo(400);
            assertThat(storedItems(listId)).containsExactly(saved);
        }
        String missing = items(UUID.randomUUID());
        assertThat(get(missing).statusCode()).isEqualTo(404);
        assertThat(post(missing, ITEM).statusCode()).isEqualTo(404);
        assertThat(get(LISTS + "/abc/items").statusCode()).isEqualTo(400);
        assertThat(jdbc.sql("SELECT count(*) FROM shopping_lists").query(Integer.class).single()).isEqualTo(listsBefore);
        assertThat(jdbc.sql("SELECT count(*) FROM items").query(Integer.class).single()).isEqualTo(itemsBefore);
    }

    @Test
    void updatesInPlaceAndDeletesOnlyTheSelectedItem() throws Exception {
        UUID listId = createList().id();
        String path = items(listId);
        Item first = createItem(path);
        Item second = createItem(path);
        String target = path + "/" + first.id();
        Item updated = new Item(first.id(), "Arroz", new BigDecimal("2.5"), "g");

        var response = put(target, UPDATE);
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(json.readValue(response.body(), Item.class)).isEqualTo(updated);
        assertThat(read(path, Item[].class)).containsExactly(updated, second);
        assertThat(storedItems(listId)).containsExactly(updated, second);

        var deletion = delete(target);
        assertThat(deletion.statusCode()).isEqualTo(204);
        assertThat(deletion.body()).isEmpty();
        assertThat(delete(target).statusCode()).isEqualTo(404);
        assertThat(put(target, UPDATE).statusCode()).isEqualTo(404);
        assertThat(read(path, Item[].class)).containsExactly(second);
        assertThat(storedItems(listId)).containsExactly(second);
    }

    @Test
    void rejectsMissingMismatchedAndMalformedIdsWithoutChangingEitherList() throws Exception {
        UUID first = createList().id();
        UUID second = createList().id();
        Item a = createItem(items(first));
        Item b = createItem(items(second));
        for (String path : List.of(items(second) + "/" + a.id(), items(UUID.randomUUID()) + "/" + a.id(),
                items(first) + "/" + UUID.randomUUID())) {
            assertThat(put(path, UPDATE).statusCode()).isEqualTo(404);
            assertThat(delete(path).statusCode()).isEqualTo(404);
        }
        for (String path : List.of(items(first) + "/1-1-1-1-1", LISTS + "/abc/items/" + a.id())) {
            assertThat(put(path, UPDATE).statusCode()).isEqualTo(400);
            assertThat(delete(path).statusCode()).isEqualTo(400);
        }
        assertThat(storedItems(first)).containsExactly(a);
        assertThat(storedItems(second)).containsExactly(b);
    }

    private List<Item> storedItems(UUID listId) {
        return jdbc.sql("SELECT id, name, quantity, unit FROM items WHERE list_id = ? ORDER BY creation_order")
                .param(listId).query(Item.class).list();
    }

    private ShoppingList createList() throws Exception {
        var response = post(LISTS, "{\"name\":\" Mercado \"}");
        assertThat(response.statusCode()).isEqualTo(201);
        return json.readValue(response.body(), ShoppingList.class);
    }

    private Item createItem(String path) throws Exception {
        var response = post(path, ITEM);
        assertThat(response.statusCode()).isEqualTo(201);
        return json.readValue(response.body(), Item.class);
    }

    private <T> T read(String path, Class<T> type) throws Exception {
        var response = get(path);
        assertThat(response.statusCode()).isEqualTo(200);
        return json.readValue(response.body(), type);
    }

    private static String items(UUID id) {
        return LISTS + "/" + id + "/items";
    }
}
