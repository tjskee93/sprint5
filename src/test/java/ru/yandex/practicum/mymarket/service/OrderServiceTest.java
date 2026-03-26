package ru.yandex.practicum.mymarket.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.model.Order;
import ru.yandex.practicum.mymarket.model.OrderItem;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.model.dto.OrderDTO;
import ru.yandex.practicum.mymarket.repository.ItemRepository;
import ru.yandex.practicum.mymarket.repository.OrderRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartService cartService;

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private OrderService orderService;

    private Order testOrder;
    private List<ItemDTO> cartItems;
    private Item testItem;

    @BeforeEach
    void setUp() {
        testOrder = new Order();
        testOrder.setId(1L);

        testItem = new Item("Тестовый товар", "Описание", "images/test.jpg", 1000L);
        testItem.setId(1L);

        OrderItem orderItem = new OrderItem();
        orderItem.setItem(testItem);
        orderItem.setTitle("Тестовый товар");
        orderItem.setPrice(1000L);
        orderItem.setQuantity(2);
        orderItem.setOrder(testOrder);
        testOrder.getItems().add(orderItem);

        cartItems = List.of(
                new ItemDTO(1L, "Тестовый товар", "Описание", "images/test.jpg", 1000L, 2)
        );
    }

    @Test
    void createOrder_ShouldCreateOrderAndClearCart() {
        when(cartService.getCartItems()).thenReturn(cartItems);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(testItem));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        Order order = orderService.createOrder();

        assertNotNull(order);
        assertEquals(1, order.getItems().size());
        assertEquals("Тестовый товар", order.getItems().get(0).getTitle());
        assertEquals(1000L, order.getItems().get(0).getPrice());
        assertEquals(2, order.getItems().get(0).getQuantity());
        verify(cartService, times(1)).clearCart();
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void createOrder_EmptyCart_ShouldThrowException() {
        when(cartService.getCartItems()).thenReturn(List.of());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.createOrder();
        });

        assertEquals("Корзина пуста", exception.getMessage());
        verify(orderRepository, never()).save(any());
        verify(cartService, never()).clearCart();
    }

    @Test
    void createOrder_ItemNotFound_ShouldThrowException() {
        when(cartService.getCartItems()).thenReturn(cartItems);
        when(itemRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.createOrder();
        });

        assertTrue(exception.getMessage().contains("Товар не найден"));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void getAllOrders_ShouldReturnListOfOrderDto() {
        when(orderRepository.findAllByOrderByOrderDateDesc()).thenReturn(List.of(testOrder));

        List<OrderDTO> orders = orderService.getAllOrders();

        assertNotNull(orders);
        assertEquals(1, orders.size());
        assertEquals(1L, orders.get(0).id());
        assertEquals(2000L, orders.get(0).totalSum());
        assertEquals(1, orders.get(0).items().size());
        assertEquals("Тестовый товар", orders.get(0).items().get(0).title());
    }

    @Test
    void getAllOrders_EmptyList_ShouldReturnEmptyList() {
        when(orderRepository.findAllByOrderByOrderDateDesc()).thenReturn(List.of());

        List<OrderDTO> orders = orderService.getAllOrders();

        assertNotNull(orders);
        assertTrue(orders.isEmpty());
    }

    @Test
    void getOrderById_ShouldReturnOrderDto() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        OrderDTO order = orderService.getOrderById(1L);

        assertNotNull(order);
        assertEquals(1L, order.id());
        assertEquals(2000L, order.totalSum());
        assertEquals(1, order.items().size());
    }

    @Test
    void getOrderById_NotFound_ShouldThrowException() {
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            orderService.getOrderById(999L);
        });

        assertEquals("Заказ не найден", exception.getMessage());
    }
}
