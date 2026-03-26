package ru.yandex.practicum.mymarket.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.model.dto.PagingDTO;
import ru.yandex.practicum.mymarket.service.ItemService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemService itemService;

    @Test
    void getItems_ShouldReturnItemsPage() throws Exception {
        List<List<ItemDTO>> items = List.of(
                List.of(new ItemDTO(1L, "Тестовый товар", "Описание", "images/test.jpg", 1000L, 0))
        );

        PagingDTO paging = new PagingDTO(5, 1, false, true);

        when(itemService.getItems(any(), any(), anyInt(), anyInt()))
                .thenReturn(items);
        when(itemService.getPagingInfo(any(), any(), anyInt(), anyInt()))
                .thenReturn(paging);

        mockMvc.perform(get("/items")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("items"))
                .andExpect(model().attributeExists("items"))
                .andExpect(model().attributeExists("paging"));
    }

    @Test
    void updateCart_ShouldRedirect() throws Exception {
        mockMvc.perform(post("/items")
                        .param("id", "1")
                        .param("action", "PLUS")
                        .param("pageNumber", "1")
                        .param("pageSize", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/items?sort=NO&pageNumber=1&pageSize=5"));
    }

    @Test
    void updateCart_WithSearch_ShouldRedirectWithSearch() throws Exception {
        mockMvc.perform(post("/items")
                        .param("id", "1")
                        .param("search", "тест")
                        .param("action", "PLUS")
                        .param("sort", "ALPHA")
                        .param("pageNumber", "2")
                        .param("pageSize", "10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("/items?search=*&sort=ALPHA&pageNumber=2&pageSize=10"));
    }
}