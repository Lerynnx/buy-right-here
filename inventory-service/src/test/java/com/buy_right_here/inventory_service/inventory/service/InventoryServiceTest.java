package com.buy_right_here.inventory_service.inventory.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.buy_right_here.inventory_service.inventory.StockLabel;
import com.buy_right_here.inventory_service.inventory.dto.InventoryDTO;
import com.buy_right_here.inventory_service.inventory.entity.Inventory;
import com.buy_right_here.inventory_service.mapper.InventoryMapper;
import com.buy_right_here.inventory_service.messaging.InventoryLabelPublisher;
import com.buy_right_here.inventory_service.repository.InventoryRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private InventoryMapper inventoryMapper;

    @Mock
    private InventoryLabelPublisher labelPublisher;

    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        inventoryService = new InventoryService(inventoryRepository, inventoryMapper, labelPublisher);
    }

    @Test
    void getAllAppliesOffsetAndLimit() {
        Inventory first = inventory(1L, 10, true);
        Inventory second = inventory(2L, 5, true);
        when(inventoryRepository.findAllByActiveTrueOrderByProductIdAsc()).thenReturn(Flux.just(first, second));
        when(inventoryMapper.toDto(second)).thenReturn(dto(2, 2, 5, true));

        List<InventoryDTO> result = inventoryService.getAll(1, 1).collectList().block();

        assertEquals(List.of(dto(2, 2, 5, true)), result);
    }

    @Test
    void createResetsIdPreservesActiveFlagAndPublishesLabel() {
        InventoryDTO input = dto(99, 7, 3, false);
        Inventory entity = inventory(99L, 3, false);
        entity.setVersion(null);
        Inventory saved = inventory(10L, 3, false);
        InventoryDTO expected = dto(10, 7, 3, false);
        when(inventoryMapper.toEntity(input)).thenReturn(entity);
        when(inventoryRepository.save(entity)).thenReturn(Mono.just(saved));
        when(inventoryMapper.toDto(saved)).thenReturn(expected);
        when(labelPublisher.publish(7L, StockLabel.LAST_UNITS, 1L)).thenReturn(Mono.empty());

        InventoryDTO result = inventoryService.create(input).block();

        assertEquals(expected, result);
        assertNull(entity.getId());
        assertFalse(entity.isActive());
        verify(labelPublisher).publish(7L, StockLabel.LAST_UNITS, 1L);
    }

    @Test
    void createPublishesSoldOutTagWhenStockIsZero() {
        InventoryDTO input = dto(0, 7, 0, true);
        Inventory entity = inventory(null, 0, false);
        Inventory saved = inventory(10L, 0, true);
        when(inventoryMapper.toEntity(input)).thenReturn(entity);
        when(inventoryRepository.save(entity)).thenReturn(Mono.just(saved));
        when(inventoryMapper.toDto(saved)).thenReturn(dto(10, 7, 0, true));
        when(labelPublisher.publish(7L, StockLabel.SOLD_OUT, 1L)).thenReturn(Mono.empty());

        inventoryService.create(input).block();

        verify(labelPublisher).publish(7L, StockLabel.SOLD_OUT, 1L);
    }

    @Test
    void updateReturnsNullWhenProductDoesNotExist() {
        when(inventoryRepository.findByProductIdAndActiveTrue(7L)).thenReturn(Mono.empty());

        assertNull(inventoryService.update(7L, dto(0, 7, 10, true)).block());

        verifyNoInteractions(labelPublisher);
    }

    @Test
    void updatePublishesOnlyWhenStockLabelChanges() {
        Inventory current = inventory(10L, 21, true);
        InventoryDTO input = dto(0, 7, 20, true);
        InventoryDTO expected = dto(10, 7, 20, true);
        when(inventoryRepository.findByProductIdAndActiveTrue(7L)).thenReturn(Mono.just(current));
        when(inventoryRepository.save(current)).thenAnswer(invocation -> {
            current.setVersion(current.getVersion() + 1);
            return Mono.just(current);
        });
        when(inventoryMapper.toDto(current)).thenReturn(expected);
        when(labelPublisher.publish(7L, StockLabel.LAST_UNITS, 2L)).thenReturn(Mono.empty());

        assertEquals(expected, inventoryService.update(7L, input).block());

        verify(labelPublisher).publish(7L, StockLabel.LAST_UNITS, 2L);
        assertEquals(20, current.getStock());
    }

    @Test
    void updatePublishesLowStockAtThreshold() {
        Inventory current = inventory(10L, 101, true);
        InventoryDTO input = dto(0, 7, 100, true);
        InventoryDTO expected = dto(10, 7, 100, true);
        when(inventoryRepository.findByProductIdAndActiveTrue(7L)).thenReturn(Mono.just(current));
        when(inventoryRepository.save(current)).thenAnswer(invocation -> {
            current.setVersion(current.getVersion() + 1);
            return Mono.just(current);
        });
        when(inventoryMapper.toDto(current)).thenReturn(expected);
        when(labelPublisher.publish(7L, StockLabel.LOW_STOCK, 2L)).thenReturn(Mono.empty());

        assertEquals(expected, inventoryService.update(7L, input).block());

        verify(labelPublisher).publish(7L, StockLabel.LOW_STOCK, 2L);
        assertEquals(100, current.getStock());
    }

    @Test
    void updatePublishesInStockTagAboveLowStockThreshold() {
        Inventory current = inventory(10L, 100, true);
        InventoryDTO input = dto(0, 7, 101, true);
        InventoryDTO expected = dto(10, 7, 101, true);
        when(inventoryRepository.findByProductIdAndActiveTrue(7L)).thenReturn(Mono.just(current));
        when(inventoryRepository.save(current)).thenAnswer(invocation -> {
            current.setVersion(current.getVersion() + 1);
            return Mono.just(current);
        });
        when(inventoryMapper.toDto(current)).thenReturn(expected);
        when(labelPublisher.publish(7L, StockLabel.IN_STOCK, 2L)).thenReturn(Mono.empty());

        assertEquals(expected, inventoryService.update(7L, input).block());

        verify(labelPublisher).publish(7L, StockLabel.IN_STOCK, 2L);
        assertEquals(101, current.getStock());
    }

    @Test
    void deleteLogicallyDeactivatesExistingInventory() {
        Inventory current = inventory(10L, 20, true);
        when(inventoryRepository.findByProductIdAndActiveTrue(7L)).thenReturn(Mono.just(current));
        when(inventoryRepository.save(current)).thenReturn(Mono.just(current));

        assertTrue(inventoryService.deleteLogically(7L).block());

        assertFalse(current.isActive());
        verify(inventoryRepository).save(current);
    }

    private static Inventory inventory(Long id, int stock, boolean active) {
        Inventory inventory = new Inventory(id, 7L, stock, active);
        inventory.setVersion(1L);
        return inventory;
    }

    private static InventoryDTO dto(long id, long productId, int stock, boolean active) {
        return new InventoryDTO(id, productId, stock, active);
    }
}
