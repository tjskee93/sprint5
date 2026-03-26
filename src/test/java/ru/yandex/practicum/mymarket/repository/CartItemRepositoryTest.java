package ru.yandex.practicum.mymarket.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.yandex.practicum.mymarket.model.CartItem;
import ru.yandex.practicum.mymarket.model.Item;


import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class CartItemRepositoryTest {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ItemRepository itemRepository;

    private Item testItem;
    private CartItem testCartItem;

    @BeforeEach
    void setUp() {
        testItem = new Item("Тестовый товар", "Описание", "images/test.jpg", 1000L);
        testItem = itemRepository.save(testItem);

        testCartItem = new CartItem(testItem, 2);
        testCartItem = cartItemRepository.save(testCartItem);
    }

    @Test
    void save_ShouldPersistCartItem() {
        Item newItem = new Item("Новый товар", "Описание", "images/test2.jpg", 500L);
        newItem = itemRepository.save(newItem);

        CartItem newCartItem = new CartItem(newItem, 3);
        CartItem saved = cartItemRepository.save(newCartItem);

        assertNotNull(saved.getId());
        assertEquals(3, saved.getQuantity());
        assertEquals(newItem.getId(), saved.getItem().getId());
    }

    @Test
    void findByItem_ShouldReturnCartItem() {
        Optional<CartItem> found = cartItemRepository.findByItem(testItem);

        assertTrue(found.isPresent());
        assertEquals(2, found.get().getQuantity());
    }

    @Test
    void findByItem_NotFound_ShouldReturnEmpty() {
        Item nonExistentItem = new Item("Несуществующий", "Описание", "images/test.jpg", 100L);
        nonExistentItem.setId(999L);

        Optional<CartItem> found = cartItemRepository.findByItem(nonExistentItem);

        assertFalse(found.isPresent());
    }

    @Test
    void findAll_ShouldReturnAllCartItems() {
        Item item2 = new Item("Второй товар", "Описание", "images/test.jpg", 2000L);
        item2 = itemRepository.save(item2);
        CartItem cartItem2 = new CartItem(item2, 1);
        cartItemRepository.save(cartItem2);

        List<CartItem> all = cartItemRepository.findAll();

        assertEquals(2, all.size());
    }

    @Test
    void deleteByItem_ShouldRemoveCartItem() {
        cartItemRepository.deleteByItem(testItem);

        Optional<CartItem> found = cartItemRepository.findByItem(testItem);

        assertFalse(found.isPresent());
    }

    @Test
    void delete_ShouldRemoveCartItem() {
        cartItemRepository.delete(testCartItem);

        Optional<CartItem> found = cartItemRepository.findById(testCartItem.getId());

        assertFalse(found.isPresent());
    }
}