package com.ecommerce.inventory.controller;

import com.ecommerce.inventory.dto.InventoryCheckDTO;
import com.ecommerce.inventory.dto.InventoryCheckResponse;
import com.ecommerce.inventory.dto.InventoryDTO;
import com.ecommerce.inventory.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @PostMapping
    public ResponseEntity<InventoryDTO> createInventory(@Valid @RequestBody InventoryDTO inventoryDTO) {
        return new ResponseEntity<>(inventoryService.createInventory(inventoryDTO), HttpStatus.CREATED);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<InventoryDTO> getInventoryByProductId(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getInventoryByProductId(productId));
    }

    @GetMapping
    public ResponseEntity<List<InventoryDTO>> getAllInventory() {
        return ResponseEntity.ok(inventoryService.getAllInventory());
    }

    @PutMapping("/product/{productId}")
    public ResponseEntity<InventoryDTO> updateInventory(@PathVariable Long productId, @RequestParam Integer quantity) {
        return ResponseEntity.ok(inventoryService.updateInventory(productId, quantity));
    }

    @PostMapping("/check")
    public ResponseEntity<InventoryCheckResponse> checkInventory(@Valid @RequestBody InventoryCheckDTO checkDTO) {
        return ResponseEntity.ok(inventoryService.checkInventory(checkDTO));
    }

    @PostMapping("/reduce/{productId}")
    public ResponseEntity<Void> reduceInventory(@PathVariable Long productId, @RequestParam Integer quantity) {
        inventoryService.reduceInventory(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/reserve/{productId}")
    public ResponseEntity<Void> reserveInventory(@PathVariable Long productId, @RequestParam Integer quantity) {
        inventoryService.reserveInventory(productId, quantity);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/release/{productId}")
    public ResponseEntity<Void> releaseReservedInventory(@PathVariable Long productId, @RequestParam Integer quantity) {
        inventoryService.releaseReservedInventory(productId, quantity);
        return ResponseEntity.ok().build();
    }
}
