package ru.yandex.practicum.mymarket.service;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import ru.yandex.practicum.mymarket.model.CartItem;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.model.dto.PagingDTO;
import ru.yandex.practicum.mymarket.repository.CartItemRepository;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final CartItemRepository cartItemRepository;

    public ItemService(ItemRepository itemRepository, CartItemRepository cartItemRepository) {
        this.itemRepository = itemRepository;
        this.cartItemRepository = cartItemRepository;
    }

    public List<List<ItemDTO>> getItems(String search, String sort, int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
        Page<Item> itemPage;

        if (search != null && !search.trim().isEmpty()) {
            String searchTerm = search.trim();
            switch (sort) {
                case "ALPHA":
                    itemPage = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByTitleAsc(
                            searchTerm, searchTerm, pageable);
                    break;
                case "PRICE":
                    itemPage = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByPriceAsc(
                            searchTerm, searchTerm, pageable);
                    break;
                default:
                    itemPage = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                            searchTerm, searchTerm, pageable);
            }
        } else {
            switch (sort) {
                case "ALPHA":
                    itemPage = itemRepository.findAllByOrderByTitleAsc(pageable);
                    break;
                case "PRICE":
                    itemPage = itemRepository.findAllByOrderByPriceAsc(pageable);
                    break;
                default:
                    itemPage = itemRepository.findAll(pageable);
            }
        }

        List<ItemDTO> items = itemPage.getContent().stream()
                .map(item -> {
                    int count = cartItemRepository.findByItem(item)
                            .map(cartItem -> cartItem.getQuantity())
                            .orElse(0);
                    item.setCount(count);
                    return ItemDTO.fromEntity(item);
                })
                .collect(Collectors.toList());

        List<List<ItemDTO>> rows = new ArrayList<>();
        for (int i = 0; i < items.size(); i += 3) {
            List<ItemDTO> row = new ArrayList<>();
            for (int j = i; j < i + 3 && j < items.size(); j++) {
                row.add(items.get(j));
            }
            while (row.size() < 3) {
                row.add(new ItemDTO(-1L, "", "", "", 0L, 0));
            }
            rows.add(row);
        }

        return rows;
    }

    public PagingDTO getPagingInfo(String search, String sort, int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber - 1, pageSize);
        Page<Item> itemPage;

        if (search != null && !search.trim().isEmpty()) {
            String searchTerm = search.trim();
            switch (sort) {
                case "ALPHA":
                    itemPage = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByTitleAsc(
                            searchTerm, searchTerm, pageable);
                    break;
                case "PRICE":
                    itemPage = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByPriceAsc(
                            searchTerm, searchTerm, pageable);
                    break;
                default:
                    itemPage = itemRepository.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                            searchTerm, searchTerm, pageable);
            }
        } else {
            switch (sort) {
                case "ALPHA":
                    itemPage = itemRepository.findAllByOrderByTitleAsc(pageable);
                    break;
                case "PRICE":
                    itemPage = itemRepository.findAllByOrderByPriceAsc(pageable);
                    break;
                default:
                    itemPage = itemRepository.findAll(pageable);
            }
        }

        return new PagingDTO(
                pageSize,
                pageNumber,
                itemPage.hasPrevious(),
                itemPage.hasNext()
        );
    }

    public ItemDTO getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        int count = cartItemRepository.findByItem(item)
                .map(cartItem -> cartItem.getQuantity())
                .orElse(0);
        item.setCount(count);

        return ItemDTO.fromEntity(item);
    }

    @Transactional
    public void updateCart(Long id, String action) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Товар не найден"));

        var cartItemOpt = cartItemRepository.findByItem(item);

        switch (action) {
            case "PLUS":
                if (cartItemOpt.isPresent()) {
                    CartItem cartItem = cartItemOpt.get();
                    cartItem.setQuantity(cartItem.getQuantity() + 1);
                    cartItemRepository.save(cartItem);
                } else {
                    cartItemRepository.save(new CartItem(item, 1));
                }
                break;
            case "MINUS":
                cartItemOpt.ifPresent(cartItem -> {
                    if (cartItem.getQuantity() > 1) {
                        cartItem.setQuantity(cartItem.getQuantity() - 1);
                        cartItemRepository.save(cartItem);
                    } else {
                        cartItemRepository.delete(cartItem);
                    }
                });
                break;
        }
    }
}
