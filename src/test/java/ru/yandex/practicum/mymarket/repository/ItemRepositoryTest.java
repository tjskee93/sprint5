package ru.yandex.practicum.mymarket.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;
import ru.yandex.practicum.mymarket.model.Item;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ItemRepositoryTest {

    @Autowired
    private ItemRepository itemRepository;

    private Item testItem;

    @BeforeEach
    void setUp() {
        testItem = new Item("Тестовый товар", "Описание товара", "/images/test.jpg", 1000L);
        testItem = itemRepository.save(testItem);
    }

    @Test
    void save_ShouldPersistItem() {
        Item newItem = new Item("Новый товар", "Новое описание", "images/test.jpg", 2000L);
        Item savedItem = itemRepository.save(newItem);

        assertNotNull(savedItem.getId());
        assertEquals("Новый товар", savedItem.getTitle());
        assertEquals(2000L, savedItem.getPrice());
    }

    @Test
    void findById_ShouldReturnItem() {
        Optional<Item> found = itemRepository.findById(testItem.getId());

        assertTrue(found.isPresent());
        assertEquals(testItem.getTitle(), found.get().getTitle());
    }

    @Test
    void findByTitleContainingIgnoreCase_ShouldReturnMatchingItems() {
        Page<Item> items = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                "тестовый", "тестовый", PageRequest.of(0, 10));

        assertFalse(items.isEmpty());
        assertEquals(1, items.getTotalElements());
    }

    @Test
    void findAllByOrderByTitleAsc_ShouldReturnSortedItems() {
        Item item2 = new Item("Тест товар", "Описание", "images/test.jpg", 500L);
        itemRepository.save(item2);

        Page<Item> items = itemRepository.findAllByOrderByTitleAsc(PageRequest.of(0, 10));

        assertEquals("Тест товар", items.getContent().get(0).getTitle());
        assertEquals("Тестовый товар", items.getContent().get(1).getTitle());
    }

    @Test
    void findAllByOrderByPriceAsc_ShouldReturnSortedByPrice() {
        Item cheapItem = new Item("Дешевый", "Описание", "images/test.jpg", 100L);
        Item expensiveItem = new Item("Дорогой", "Описание", "images/test2.jpg", 1000L);
        itemRepository.save(cheapItem);
        itemRepository.save(expensiveItem);

        Page<Item> items = itemRepository.findAllByOrderByPriceAsc(PageRequest.of(0, 10));

        assertEquals(100L, items.getContent().get(0).getPrice());
    }

    @Test
    void delete_ShouldRemoveItem() {
        itemRepository.delete(testItem);

        Optional<Item> found = itemRepository.findById(testItem.getId());

        assertFalse(found.isPresent());
    }
}
