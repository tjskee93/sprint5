package ru.yandex.practicum.mymarket.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<OrderItem> items = new ArrayList<>();

    @Transient
    private Long totalSum;

    public Order() {
        this.orderDate = LocalDateTime.now();
    }

    public Long getTotalSum() {
        if (totalSum == null && items != null) {
            totalSum = items.stream()
                    .mapToLong(item -> item.getPrice() * item.getQuantity())
                    .sum();
        }
        return totalSum;
    }
}
