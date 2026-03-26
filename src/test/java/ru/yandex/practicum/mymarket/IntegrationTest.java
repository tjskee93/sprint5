package ru.yandex.practicum.mymarket;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ItemRepository itemRepository;
    private Long testItemId;

    @BeforeEach
    void setUp() {
        itemRepository.deleteAll();

        Item item = new Item("Интеграционный тест", "Описание", "images/test.jpg", 1000L);
        Item savedItem = itemRepository.save(item);
        testItemId = savedItem.getId();

        Item item2 = new Item("Ааа товар", "Описание", "images/test1.jpg", 500L);
        Item item3 = new Item("Яяя товар", "Описание", "images/test2.jpg", 2000L);
        itemRepository.save(item2);
        itemRepository.save(item3);
    }

    @Test
    void fullWorkflow_ShouldWorkCorrectly() throws Exception {
        mockMvc.perform(get("/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"));

        mockMvc.perform(post("/items")
                        .param("id", testItemId.toString())
                        .param("action", "PLUS")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/cart/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Интеграционный тест")));

        mockMvc.perform(post("/buy"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/orders/*?newOrder=true"));

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Интеграционный тест")));

        mockMvc.perform(get("/cart/items"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Интеграционный тест"))));
    }

    @Test
    void search_ShouldWorkCorrectly() throws Exception {
        mockMvc.perform(get("/items")
                        .param("search", "тест"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Интеграционный тест")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Ааа товар"))));
    }

    @Test
    void searchAndSort_ShouldWorkCorrectly() throws Exception {
        Item item2 = new Item("Ааа товар", "Описание", "/images/a.jpg", 500L);
        Item item3 = new Item("Яяя товар", "Описание", "/images/ya.jpg", 2000L);
        itemRepository.save(item2);
        itemRepository.save(item3);

        mockMvc.perform(get("/items")
                        .param("search", "тест"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Интеграционный тест")))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Ааа товар"))));

        mockMvc.perform(get("/items")
                        .param("sort", "ALPHA"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Ааа товар")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Интеграционный тест")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Яяя товар")));

        mockMvc.perform(get("/items")
                        .param("sort", "PRICE"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("500 руб")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("1000 руб")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("2000 руб")));
    }
}