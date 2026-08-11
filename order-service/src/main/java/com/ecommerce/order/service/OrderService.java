package com.ecommerce.order.service;

import com.ecommerce.order.dto.OrderEvent;
import com.ecommerce.order.dto.OrderRequest;
import com.ecommerce.order.entity.Order;
import com.ecommerce.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.UUID;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final String TOPIC = "order-placed-topic";

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final WebClient.Builder webClientBuilder;

    public OrderService(OrderRepository orderRepository,
                        KafkaTemplate<String, OrderEvent> kafkaTemplate,
                        WebClient.Builder webClientBuilder) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.webClientBuilder = webClientBuilder;
    }

    public String placeOrder(OrderRequest orderRequest) {
        log.info("Checking stock availability for itemId: {} quantity: {}",
                orderRequest.getItemId(), orderRequest.getQuantity());

        // Step 1: Synchronous stock check via WebClient
        Boolean isInStock = webClientBuilder.build()
                .get()
                .uri("http://localhost:8080/api/items/stock/check",
                        uriBuilder -> uriBuilder
                                .queryParam("itemId", orderRequest.getItemId())
                                .queryParam("requestedQuantity", orderRequest.getQuantity())
                                .build())
                .retrieve()
                .bodyToMono(Boolean.class)
                .block();

        // Step 2: If not in stock, fail
        if (isInStock == null || !isInStock) {
            log.warn("ORDER FAILED — Insufficient stock for itemId: {}", orderRequest.getItemId());
            return "ORDER FAILED — Insufficient stock for Item ID: " + orderRequest.getItemId();
        }

        // Step 3: Generate UUID, save order with status SUCCESS
        String orderNumber = UUID.randomUUID().toString();
        Order order = new Order(orderNumber, "SUCCESS");
        orderRepository.save(order);
        log.info("Order saved: {}", order);

        // Step 4: Publish OrderEvent to Kafka asynchronously
        OrderEvent orderEvent = new OrderEvent(orderNumber, orderRequest.getItemId(), orderRequest.getQuantity());
        kafkaTemplate.send(TOPIC, orderEvent);
        log.info("OrderEvent published to '{}': {}", TOPIC, orderEvent);

        // Step 5: Return success
        return "ORDER SUCCESS — Order Number: " + orderNumber;
    }
}
