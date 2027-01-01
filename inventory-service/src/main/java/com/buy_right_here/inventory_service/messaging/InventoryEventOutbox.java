package com.buy_right_here.inventory_service.messaging;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Table("inventory_event_outbox")
public class InventoryEventOutbox {

    @Id
    private Long id;

    @Column("event_id")
    private String eventId;

    private String payload;
}
