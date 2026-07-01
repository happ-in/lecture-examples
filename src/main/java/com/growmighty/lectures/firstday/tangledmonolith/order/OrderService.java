package com.growmighty.lectures.firstday.tangledmonolith.order;

import com.growmighty.lectures.firstday.tangledmonolith.payment.Payment;
import com.growmighty.lectures.firstday.tangledmonolith.payment.PaymentRepository;
import com.growmighty.lectures.firstday.tangledmonolith.payment.PaymentService;
import com.growmighty.lectures.firstday.tangledmonolith.payment.PaymentStatus;
import com.growmighty.lectures.firstday.tangledmonolith.product.Product;
import com.growmighty.lectures.firstday.tangledmonolith.product.ProductRepository;
import com.growmighty.lectures.firstday.tangledmonolith.product.ProductService;
import com.growmighty.lectures.firstday.tangledmonolith.user.User;
import com.growmighty.lectures.firstday.tangledmonolith.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserService userService;
    private final ProductService productService;
    private final PaymentService paymentService;

    @Transactional
    public OrderResult placeOrder(Long userId, List<OrderController.OrderItemRequest> requests) {
        User user = userService.getUser(userId);

        List<OrderItem> orderItems = new ArrayList<>();

        for (OrderController.OrderItemRequest request : requests) {
            Product product = productService.getProduct(request.productId());
            OrderItem orderItem = OrderItem.create(product.getId(), request.quantity());
            orderItems.add(orderItem);
            product.decreaseStock(request.quantity());
        }

        Order order = Order.create(user.getId(), orderItems);
        Payment payment = paymentService.pay(order.getTotalAmount().getValue());

        order.assignPayment(payment.getId());
        order.setStatus(OrderStatus.PAID);

        Order saved = orderRepository.save(order);
        return new OrderResult(saved.getId());
    }

    public List<OrderResult> getOrders() {
        List<Order> orders = orderRepository.findAll();
        return orders.stream().map(e -> new OrderResult(e.getId())).toList();
    }
}
