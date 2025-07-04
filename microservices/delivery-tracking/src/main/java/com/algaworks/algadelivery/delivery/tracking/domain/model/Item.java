package com.algaworks.algadelivery.delivery.tracking.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@ToString(of = "id")
public class Item {

    @Id
    @EqualsAndHashCode.Include
    private UUID id;

    private String name;
    private Integer quantity;

    @ManyToOne(optional = false)
    @JsonIgnore
    private Delivery delivery;

    static Item brandNew(String name, Integer quantity, Delivery delivery) {
        return new Item(UUID.randomUUID(), name, quantity, delivery);
    }
}