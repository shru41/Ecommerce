package com.ecommerce.inventory.service;

import com.ecommerce.inventory.dto.InventoryCheckDTO;
import com.ecommerce.inventory.dto.InventoryCheckResponse;
import com.ecommerce.inventory.dto.InventoryDTO;
import com.ecommerce.inventory.entity.Inventory;
import com.ecommerce.inventory.exception.InsufficientInventoryException;
import com.ecommerce.inventory.exception.ResourceNotFoundException;
import com.ecommerce.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    @Transactional
    public InventoryDTO createInventory(InventoryDTO inventoryDTO) {
        if (inventoryRepository.findByProductId(inventoryDTO.getProductId()).isPresent()) {
            throw new RuntimeException("Inventory already exists for product: " + inventoryDTO.getProductId());
        }

        Inventory inventory = new Inventory();
        inventory.setProductId(inventoryDTO.getProductId());
        inventory.setQuantity(inventoryDTO.getQuantity());
        inventory.setReservedQuantity(0);

        Inventory saved = inventoryRepository.save(inventory);
        return mapToDTO(saved);
    }

    public InventoryDTO getInventoryByProductId(Long productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));
        return mapToDTO(inventory);
    }

    public List<InventoryDTO> getAllInventory() {
        return inventoryRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public InventoryDTO updateInventory(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

        inventory.setQuantity(quantity);
        inventory.setLastUpdated(java.time.LocalDateTime.now());

        return mapToDTO(inventoryRepository.save(inventory));
    }

    @Transactional
    public InventoryCheckResponse checkInventory(InventoryCheckDTO checkDTO) {
        List<InventoryCheckResponse.InsufficientInventoryItem> insufficientItems = new ArrayList<>();
        boolean allAvailable = true;

        for (Map.Entry<Long, Integer> entry : checkDTO.getProductQuantities().entrySet()) {
            Long productId = entry.getKey();
            Integer requestedQuantity = entry.getValue();

            Inventory inventory = inventoryRepository.findByProductId(productId)
                    .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

            Integer available = inventory.getAvailableQuantity();
            if (available < requestedQuantity) {
                allAvailable = false;
                insufficientItems.add(new InventoryCheckResponse.InsufficientInventoryItem(
                    productId, requestedQuantity, available
                ));
            }
        }

        return new InventoryCheckResponse(allAvailable, insufficientItems);
    }

    @Transactional
    public void reduceInventory(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

        if (inventory.getAvailableQuantity() < quantity) {
            throw new InsufficientInventoryException(
                String.format("Insufficient inventory for product %d. Available: %d, Requested: %d",
                    productId, inventory.getAvailableQuantity(), quantity)
            );
        }

        inventory.setQuantity(inventory.getQuantity() - quantity);
        inventory.setReservedQuantity(Math.max(0, inventory.getReservedQuantity() - quantity));
        inventory.setLastUpdated(java.time.LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void reserveInventory(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

        if (inventory.getAvailableQuantity() < quantity) {
            throw new InsufficientInventoryException(
                String.format("Insufficient inventory for product %d. Available: %d, Requested: %d",
                    productId, inventory.getAvailableQuantity(), quantity)
            );
        }

        inventory.setReservedQuantity(inventory.getReservedQuantity() + quantity);
        inventory.setLastUpdated(java.time.LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    @Transactional
    public void releaseReservedInventory(Long productId, Integer quantity) {
        Inventory inventory = inventoryRepository.findByProductIdWithLock(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product: " + productId));

        if (inventory.getReservedQuantity() < quantity) {
            throw new RuntimeException("Cannot release more than reserved quantity");
        }

        inventory.setReservedQuantity(inventory.getReservedQuantity() - quantity);
        inventory.setLastUpdated(java.time.LocalDateTime.now());
        inventoryRepository.save(inventory);
    }

    private InventoryDTO mapToDTO(Inventory inventory) {
        InventoryDTO dto = new InventoryDTO();
        dto.setId(inventory.getId());
        dto.setProductId(inventory.getProductId());
        dto.setQuantity(inventory.getQuantity());
        dto.setReservedQuantity(inventory.getReservedQuantity());
        dto.setAvailableQuantity(inventory.getAvailableQuantity());
        return dto;
    }
}
