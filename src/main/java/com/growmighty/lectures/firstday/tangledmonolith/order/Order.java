package com.growmighty.lectures.firstday.tangledmonolith.order;

import com.growmighty.lectures.firstday.tangledmonolith.payment.Payment;
import com.growmighty.lectures.firstday.tangledmonolith.user.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    private List<OrderItem> items = new ArrayList<>();

    private Long paymentId;

    @Embedded
    @AttributeOverride(
            name = "value",
            column = @Column(name="total_amount", nullable = false)
    )
    private Money totalAmount;

    @Setter
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    private Order(Long userId, List<OrderItem> items) {
        validateItems(items);
        items.forEach(this::addOrderItem);
        this.userId = userId;
        this.status = OrderStatus.CREATED;
        this.totalAmount = calTotalMoney(items);
    }

    public static Order create(Long userId, List<OrderItem> items) {
        return new Order(userId, items);
    }

    private void validateItems(List<OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalStateException("주문할 상품이 없습니다.");
        }
    }

    private Money calTotalMoney(List<OrderItem> items) {
        return items.stream().map(item -> item.getPrice().multiply(item.getQuantity()))
                .reduce(Money.zero(), Money::plus);
    }

    public void assignPayment(Long paymentId) {
        this.paymentId = paymentId;
    }

    private void addOrderItem(OrderItem item) {
        this.items.add(item);

        if (item.getOrder() != this) {
            item.assignOrder(this);
        }
    }
}
