package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.DispatchEvent;
import com.ecommerce.inventory.entity.Item;
import com.ecommerce.inventory.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class KafkaConsumerService {

    private static final Logger log = LoggerFactory.getLogger(KafkaConsumerService.class);

    private final ItemRepository itemRepository;

    public KafkaConsumerService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    @KafkaListener(topics = "order-dispatch-topic", groupId = "inventory-group")
    public void consumeDispatchEvent(DispatchEvent dispatchEvent) {
        log.info("Received DispatchEvent from 'order-dispatch-topic': {}", dispatchEvent);

        itemRepository.findById(dispatchEvent.getItemId()).ifPresentOrElse(
                item -> {
                    int updatedQuantity = item.getQuantity() - dispatchEvent.getQuantity();
                    item.setQuantity(Math.max(updatedQuantity, 0));
                    itemRepository.save(item);
                    System.out.println("STATUS: DISPATCHED. Stock updated for Item ID: " + item.getId());
                    log.info("Stock updated — Item: {}, New Quantity: {}", item.getName(), item.getQuantity());
                },
                () -> log.warn("Item with id {} not found. Cannot update stock.", dispatchEvent.getItemId())
        );
    }
}
