package ru.yandex.practicum.mymarket.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.model.Order;
import ru.yandex.practicum.mymarket.model.OrderItem;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class OrderRepositoryTest {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ItemRepository itemRepository;

    private Order testOrder;
    private Item testItem;

    @BeforeEach
    void setUp() {
        testItem = new Item("Тестовый товар", "Описание", "images/test.jpg", 1000L);
        testItem = itemRepository.save(testItem);

        testOrder = new Order();

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(testOrder);
        orderItem.setItem(testItem);
        orderItem.setTitle(testItem.getTitle());
        orderItem.setPrice(testItem.getPrice());
        orderItem.setQuantity(2);

        testOrder.getItems().add(orderItem);
        testOrder = orderRepository.save(testOrder);
    }

    @Test
    void save_ShouldPersistOrder() {
        Order newOrder = new Order();

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(newOrder);
        orderItem.setItem(testItem);
        orderItem.setTitle(testItem.getTitle());
        orderItem.setPrice(testItem.getPrice());
        orderItem.setQuantity(1);

        newOrder.getItems().add(orderItem);
        Order saved = orderRepository.save(newOrder);

        assertNotNull(saved.getId());
        assertNotNull(saved.getOrderDate());
        assertEquals(1, saved.getItems().size());
    }

    @Test
    void findById_ShouldReturnOrder() {
        Optional<Order> found = orderRepository.findById(testOrder.getId());

        assertTrue(found.isPresent());
        assertEquals(testOrder.getId(), found.get().getId());
        assertEquals(1, found.get().getItems().size());
    }

    @Test
    void findAllByOrderByOrderDateDesc_ShouldReturnOrdersSorted() throws InterruptedException {
        Order order2 = new Order();
        Thread.sleep(1000);
        Order order3 = new Order();

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order2);
        orderItem.setItem(testItem);
        orderItem.setTitle(testItem.getTitle());
        orderItem.setPrice(testItem.getPrice());
        orderItem.setQuantity(1);
        order2.getItems().add(orderItem);

        OrderItem orderItem2 = new OrderItem();
        orderItem2.setOrder(order3);
        orderItem2.setItem(testItem);
        orderItem2.setTitle(testItem.getTitle());
        orderItem2.setPrice(testItem.getPrice());
        orderItem2.setQuantity(1);
        order3.getItems().add(orderItem2);

        orderRepository.save(order2);
        orderRepository.save(order3);

        List<Order> orders = orderRepository.findAllByOrderByOrderDateDesc();

        assertTrue(orders.size() >= 3);
        assertTrue(orders.get(0).getOrderDate().isAfter(orders.get(1).getOrderDate()) ||
                orders.get(0).getOrderDate().isEqual(orders.get(1).getOrderDate()));
    }

    @Test
    void delete_ShouldRemoveOrder() {
        orderRepository.delete(testOrder);

        Optional<Order> found = orderRepository.findById(testOrder.getId());

        assertFalse(found.isPresent());
    }
}
