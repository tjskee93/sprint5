package ru.yandex.practicum.mymarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import ru.yandex.practicum.mymarket.model.CartItem;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.model.dto.PagingDTO;
import ru.yandex.practicum.mymarket.repository.CartItemRepository;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @InjectMocks
    private ItemService itemService;

    private Item testItem;
    private CartItem testCartItem;

    @BeforeEach
    void setUp() {
        testItem = new Item("Тестовый товар", "Описание", "images/test.jpg", 1000L);
        testItem.setId(1L);
        testCartItem = new CartItem(testItem, 2);
    }

    @Test
    void getItems_WithoutSearchAndSort_ShouldReturnAllItems() {
        Page<Item> itemPage = new PageImpl<>(List.of(testItem));
        when(itemRepository.findAll(any(PageRequest.class))).thenReturn(itemPage);
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.empty());

        List<List<ItemDTO>> items = itemService.getItems(null, "NO", 1, 5);

        assertNotNull(items);
        assertEquals(1, items.size());
        assertEquals(3, items.get(0).size()); // 3 колонки
        assertEquals(testItem.getTitle(), items.get(0).get(0).title());
    }

    @Test
    void getItems_WithSearch_ShouldReturnFilteredItems() {
        Page<Item> itemPage = new PageImpl<>(List.of(testItem));
        when(itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                anyString(), anyString(), any(PageRequest.class)))
                .thenReturn(itemPage);
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.empty());

        List<List<ItemDTO>> items = itemService.getItems("тест", "NO", 1, 5);

        assertNotNull(items);
        assertEquals(1, items.size());
    }

    @Test
    void getItems_WithSortByPrice_ShouldReturnSortedItems() {
        Page<Item> itemPage = new PageImpl<>(List.of(testItem));
        when(itemRepository.findAllByOrderByPriceAsc(any(PageRequest.class)))
                .thenReturn(itemPage);
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.empty());

        List<List<ItemDTO>> items = itemService.getItems(null, "PRICE", 1, 5);

        assertNotNull(items);
        assertEquals(1, items.size());
    }

    @Test
    void getPagingInfo_ShouldReturnCorrectPagingInfo() {
        Page<Item> itemPage = new PageImpl<>(List.of(testItem), PageRequest.of(0, 5), 10);
        when(itemRepository.findAll(any(PageRequest.class))).thenReturn(itemPage);

        PagingDTO paging = itemService.getPagingInfo(null, "NO", 1, 5);

        assertNotNull(paging);
        assertEquals(5, paging.pageSize());
        assertEquals(1, paging.pageNumber());
        assertFalse(paging.hasPrevious());
        assertTrue(paging.hasNext());
    }

    @Test
    void getItemById_ShouldReturnItemDto() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.of(testCartItem));

        ItemDTO item = itemService.getItemById(1L);

        assertNotNull(item);
        assertEquals(1L, item.id());
        assertEquals("Тестовый товар", item.title());
        assertEquals(2, item.count());
    }

    @Test
    void getItemById_NotFound_ShouldThrowException() {
        when(itemRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            itemService.getItemById(999L);
        });

        assertEquals("Товар не найден", exception.getMessage());
    }

    @Test
    void updateCart_WithPlusAction_ShouldAddItem() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.empty());

        itemService.updateCart(1L, "PLUS");

        verify(cartItemRepository, times(1)).save(any(CartItem.class));
    }

    @Test
    void updateCart_WithMinusAction_ShouldRemoveItem() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.of(testCartItem));

        itemService.updateCart(1L, "MINUS");

        verify(cartItemRepository, times(1)).save(testCartItem);
        assertEquals(1, testCartItem.getQuantity());
    }
}

