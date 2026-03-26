package ru.yandex.practicum.mymarket.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.model.Order;
import ru.yandex.practicum.mymarket.model.OrderItem;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.model.dto.OrderDTO;
import ru.yandex.practicum.mymarket.repository.ItemRepository;
import ru.yandex.practicum.mymarket.repository.OrderRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CartService cartService;
    @Autowired
    private ItemRepository itemRepository;

    @Transactional
    public Order createOrder() {
        List<ItemDTO> cartItems = cartService.getCartItems();

        if (cartItems.isEmpty()) {
            throw new RuntimeException("Корзина пуста");
        }

        Order order = new Order();

        for (ItemDTO cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);

            Item item = itemRepository.findById(cartItem.id())
                    .orElseThrow(() -> new RuntimeException("Товар не найден"));

            orderItem.setItem(item);
            orderItem.setTitle(cartItem.title());
            orderItem.setPrice(cartItem.price());
            orderItem.setQuantity(cartItem.count());

            order.getItems().add(orderItem);
        }

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart();

        return savedOrder;
    }

    public List<OrderDTO> getAllOrders() {
        List<Order> orders = orderRepository.findAllByOrderByOrderDateDesc();

        return orders.stream()
                .map(order -> {
                    List<ItemDTO> items = order.getItems().stream()
                            .map(orderItem -> new ItemDTO(
                                    null,
                                    orderItem.getTitle(),
                                    null,
                                    null,
                                    orderItem.getPrice(),
                                    orderItem.getQuantity()
                            ))
                            .collect(Collectors.toList());
                    return new OrderDTO(order.getId(), items, order.getTotalSum());
                }).collect(Collectors.toList());
    }

    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Заказ не найден"));

        List<ItemDTO> items = order.getItems().stream()
                .map(orderItem -> new ItemDTO(
                        null,
                        orderItem.getTitle(),
                        null,
                        null,
                        orderItem.getPrice(),
                        orderItem.getQuantity()
                )).collect(Collectors.toList());

        return new OrderDTO(order.getId(), items, order.getTotalSum());
    }
}