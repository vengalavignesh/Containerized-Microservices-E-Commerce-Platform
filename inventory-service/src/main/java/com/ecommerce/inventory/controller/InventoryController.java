package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/items")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/stock/check")
    public ResponseEntity<Boolean> checkStock(
            @RequestParam Long itemId,
            @RequestParam int requestedQuantity) {
        boolean inStock = inventoryService.checkStock(itemId, requestedQuantity);
        return ResponseEntity.ok(inStock);
    }
}
