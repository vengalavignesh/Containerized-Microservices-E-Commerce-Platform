package com.ecommerce.inventory.service;

import com.ecommerce.inventory.entity.Item;
import com.ecommerce.inventory.repository.ItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final ItemRepository itemRepository;

    public InventoryService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public boolean checkStock(Long itemId, int requestedQuantity) {
        log.info("Checking stock for itemId: {} requestedQuantity: {}", itemId, requestedQuantity);

        return itemRepository.findById(itemId)
                .map(item -> {
                    boolean inStock = item.getQuantity() >= requestedQuantity;
                    log.info("Item '{}' — available: {}, requested: {}, inStock: {}",
                            item.getName(), item.getQuantity(), requestedQuantity, inStock);
                    return inStock;
                })
                .orElseGet(() -> {
                    log.warn("Item with id {} not found in inventory", itemId);
                    return false;
                });
    }
}
