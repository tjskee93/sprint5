package ru.yandex.practicum.mymarket.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.service.CartService;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @Test
    void getCart_ShouldReturnCartPage() throws Exception {
        List<ItemDTO> items = List.of(
                new ItemDTO(1L, "Тестовый товар", "Описание", "images/test.jpg", 1000L, 2)
        );
        when(cartService.getCartItems()).thenReturn(items);
        when(cartService.getCartTotal()).thenReturn(2000L);

        // when & then
        mockMvc.perform(get("/cart/items"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attributeExists("items", "total"));
    }

    @Test
    void updateCart_WithPlusAction_ShouldAddToCart() throws Exception {
        List<ItemDTO> items = List.of();
        when(cartService.getCartItems()).thenReturn(items);
        when(cartService.getCartTotal()).thenReturn(0L);

        mockMvc.perform(post("/cart/items")
                        .param("id", "1")
                        .param("action", "PLUS"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"));

        verify(cartService, times(1)).addToCart(1L);
    }
}