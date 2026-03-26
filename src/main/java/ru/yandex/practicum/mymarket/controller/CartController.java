package ru.yandex.practicum.mymarket.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.yandex.practicum.mymarket.model.dto.ItemDTO;
import ru.yandex.practicum.mymarket.service.CartService;

import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {
    @Autowired
    private CartService cartService;

    @GetMapping("/items")
    public String getCart(Model model) {
        List<ItemDTO> items = cartService.getCartItems();
        Long total = cartService.getCartTotal();

        model.addAttribute("items", items);
        model.addAttribute("total", total);

        return "cart";
    }

    @PostMapping("/items")
    public String updateCart(
            @RequestParam Long id,
            @RequestParam String action,
            Model model
    ) {
        switch (action) {
            case "PLUS":
                cartService.addToCart(id);
                break;
            case "MINUS":
                cartService.removeFromCart(id);
                break;
            case "DELETE":
                cartService.deleteFromCart(id);
                break;
        }

        List<ItemDTO> items = cartService.getCartItems();
        Long total = cartService.getCartTotal();

        model.addAttribute("items", items);
        model.addAttribute("total", total);

        return "cart";
    }
}
