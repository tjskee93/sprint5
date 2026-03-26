package ru.yandex.practicum.mymarket.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import ru.yandex.practicum.mymarket.model.Item;
import ru.yandex.practicum.mymarket.repository.ItemRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private ItemRepository itemRepository;

    @Override
    public void run(String... args) {
        itemRepository.save(new Item(
                "Футболка",
                "Классическая белая футболка.",
                "images/tshirt.jpg",
                1999L
        ));

        itemRepository.save(new Item(
                "Джинсы",
                "Современные джинсы темно-синего цвета.",
                "images/jeans.jpg",
                3499L
        ));

        itemRepository.save(new Item(
                "Кроссовки для бега",
                "Идеально подходят для ежедневных пробежек.",
                "images/shoes.jpg",
                4999L
        ));

        itemRepository.save(new Item(
                "Шерстяной свитер",
                "Теплый шерстяной свитер.",
                "images/sweater.jpg",
                3999L
        ));

        itemRepository.save(new Item(
                "Кожаная куртка",
                "Вечный стиль.",
                "images/jacket.jpg",
                8999L
        ));
    }
}