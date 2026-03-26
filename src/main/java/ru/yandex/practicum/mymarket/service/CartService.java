package ru.yandex.practicum.mymarket.service;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.model.CartItem;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.repository.CartItemRepository;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ItemRepository itemRepository;

    public CartService(CartItemRepository cartItemRepository, ItemRepository itemRepository) {
        this.cartItemRepository = cartItemRepository;
        this.itemRepository = itemRepository;
    }

    @Transactional
    public void addToCart(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        CartItem cartItem = cartItemRepository.findByItem(item).orElse(null);

        if (cartItem == null) {
            cartItem = new CartItem(item, 1);
            cartItemRepository.save(cartItem);
        } else {
            cartItem.setQuantity(cartItem.getQuantity() + 1);
            cartItemRepository.save(cartItem);
        }
    }

    @Transactional
    public void removeFromCart(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        CartItem cartItem = cartItemRepository.findByItem(item).orElse(null);

        if (cartItem != null) {
            if (cartItem.getQuantity() > 1) {
                cartItem.setQuantity(cartItem.getQuantity() - 1);
                cartItemRepository.save(cartItem);
            } else {
                cartItemRepository.delete(cartItem);
            }
        }
    }

    @Transactional
    public void deleteFromCart(Long itemId) {
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        cartItemRepository.deleteByItem(item);
    }

    public List<ItemDTO> getCartItems() {
        List<CartItem> cartItems = cartItemRepository.findAll();

        return cartItems.stream()
                .map(cartItem -> {
                    Item item = cartItem.getItem();
                    item.setCount(cartItem.getQuantity());
                    return ItemDTO.fromEntity(item);
                })
                .collect(Collectors.toList());
    }

    public Long getCartTotal() {
        return getCartItems().stream()
                .mapToLong(item -> item.price() * item.count())
                .sum();
    }

    @Transactional
    public void clearCart() {
        cartItemRepository.deleteAll();
    }
}
