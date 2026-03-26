package ru.yandex.practicum.mymarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mymarket.model.CartItem;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.repository.CartItemRepository;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private CartService cartService;

    private Item testItem;
    private CartItem testCartItem;

    @BeforeEach
    void setUp() {
        testItem = new Item("Тестовый товар", "Описание", "images/test.jpg", 1000L);
        testItem.setId(1L);
        testCartItem = new CartItem(testItem, 2);
        testCartItem.setId(1L);
    }

    @Test
    void addToCart_NewItem_ShouldCreateCartItem() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.empty());
        when(cartItemRepository.save(any(CartItem.class))).thenReturn(testCartItem);

        cartService.addToCart(1L);

        verify(cartItemRepository, times(1)).save(any(CartItem.class));
        verify(cartItemRepository, never()).delete(any());
    }

    @Test
    void addToCart_ExistingItem_ShouldIncreaseQuantity() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.of(testCartItem));

        cartService.addToCart(1L);

        assertEquals(3, testCartItem.getQuantity());
        verify(cartItemRepository, times(1)).save(testCartItem);
    }

    @Test
    void removeFromCart_QuantityMoreThanOne_ShouldDecreaseQuantity() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.of(testCartItem));

        cartService.removeFromCart(1L);

        assertEquals(1, testCartItem.getQuantity());
        verify(cartItemRepository, times(1)).save(testCartItem);
        verify(cartItemRepository, never()).delete(any());
    }

    @Test
    void removeFromCart_QuantityOne_ShouldDeleteCartItem() {
        testCartItem.setQuantity(1);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.of(testCartItem));

        cartService.removeFromCart(1L);

        verify(cartItemRepository, times(1)).delete(testCartItem);
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void removeFromCart_ItemNotInCart_ShouldDoNothing() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(cartItemRepository.findByItem(testItem)).thenReturn(Optional.empty());

        cartService.removeFromCart(1L);

        verify(cartItemRepository, never()).save(any());
        verify(cartItemRepository, never()).delete(any());
    }

    @Test
    void deleteFromCart_ShouldDeleteCartItem() {
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));

        cartService.deleteFromCart(1L);

        verify(cartItemRepository, times(1)).deleteByItem(testItem);
    }

    @Test
    void getCartItems_ShouldReturnListOfItemDto() {
        when(cartItemRepository.findAll()).thenReturn(List.of(testCartItem));

        List<ItemDTO> items = cartService.getCartItems();

        assertNotNull(items);
        assertEquals(1, items.size());
        assertEquals(testItem.getTitle(), items.get(0).title());
        assertEquals(2, items.get(0).count());
        assertEquals(testItem.getPrice(), items.get(0).price());
    }

    @Test
    void getCartItems_EmptyCart_ShouldReturnEmptyList() {
        when(cartItemRepository.findAll()).thenReturn(List.of());

        List<ItemDTO> items = cartService.getCartItems();

        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    @Test
    void getCartTotal_ShouldReturnTotalPrice() {
        when(cartItemRepository.findAll()).thenReturn(List.of(testCartItem));

        Long total = cartService.getCartTotal();

        assertEquals(2000L, total);
    }

    @Test
    void getCartTotal_EmptyCart_ShouldReturnZero() {
        when(cartItemRepository.findAll()).thenReturn(List.of());

        Long total = cartService.getCartTotal();

        assertEquals(0L, total);
    }

    @Test
    void clearCart_ShouldDeleteAll() {
        cartService.clearCart();

        verify(cartItemRepository, times(1)).deleteAll();
    }
}
