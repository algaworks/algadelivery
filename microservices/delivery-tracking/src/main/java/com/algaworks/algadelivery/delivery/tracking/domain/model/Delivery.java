package com.algaworks.algadelivery.delivery.tracking.domain.model;

import com.algaworks.algadelivery.delivery.tracking.domain.event.DeliveryFulfilledEvent;
import com.algaworks.algadelivery.delivery.tracking.domain.event.DeliveryPlacedEvent;
import com.algaworks.algadelivery.delivery.tracking.domain.event.DeliveryStartedEvent;
import com.algaworks.algadelivery.delivery.tracking.domain.exception.DomainException;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.domain.AbstractAggregateRoot;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@ToString(of = "id")
public class Delivery extends AbstractAggregateRoot<Delivery> {

    @Id
    @EqualsAndHashCode.Include
    private UUID id;

    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    private UUID courierId;

    private OffsetDateTime placedAt;
    private OffsetDateTime assignedAt;
    private OffsetDateTime expectedDeliveryAt;
    private OffsetDateTime fulfilledAt;

    private BigDecimal distanceFee;
    private BigDecimal courierPayout;
    private BigDecimal totalCost;

    private Integer totalItems;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "zipCode", column = @Column(name = "sender_zip_code")),
            @AttributeOverride(name = "street", column = @Column(name = "sender_street")),
            @AttributeOverride(name = "number", column = @Column(name = "sender_number")),
            @AttributeOverride(name = "complement", column = @Column(name = "sender_complement")),
            @AttributeOverride(name = "name", column = @Column(name = "sender_name")),
            @AttributeOverride(name = "phone", column = @Column(name = "sender_phone"))
    })
    private ContactPoint sender;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "zipCode", column = @Column(name = "recipient_zip_code")),
            @AttributeOverride(name = "street", column = @Column(name = "recipient_street")),
            @AttributeOverride(name = "number", column = @Column(name = "recipient_number")),
            @AttributeOverride(name = "complement", column = @Column(name = "recipient_complement")),
            @AttributeOverride(name = "name", column = @Column(name = "recipient_name")),
            @AttributeOverride(name = "phone", column = @Column(name = "recipient_phone"))
    })
    private ContactPoint recipient;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, mappedBy = "delivery")
    private List<Item> items = new ArrayList<>();

    public static Delivery draft() {
        Delivery delivery = new Delivery();
        delivery.id = UUID.randomUUID();
        delivery.status = DeliveryStatus.DRAFT;
        delivery.totalItems = 0;
        return delivery;
    }

    public UUID addItem(String name, int quantity) {
        verifyIfCanBeEdited();
        Item item = Item.brandNew(name, quantity, this);
        items.add(item);
        calculateTotalItems();
        return item.getId();
    }

    public void removeItem(UUID id) {
        verifyIfCanBeEdited();
        items.removeIf(item -> item.getId().equals(id));
        calculateTotalItems();
    }

    public void removeItems() {
        verifyIfCanBeEdited();
        items.clear();
        totalItems = 0;
    }

    public void editPreparationDetails(PreparationDetails details) {
        verifyIfCanBeEdited();

        this.sender = details.getSender();
        this.recipient = details.getRecipient();
        this.distanceFee = details.getDistanceFee();
        this.courierPayout = details.getCourierPayout();
        this.expectedDeliveryAt = OffsetDateTime.now().plus(details.getExpectedDeliveryTime());
        this.totalCost = distanceFee.add(courierPayout);
    }

    public void place() {
        if (!status.equals(DeliveryStatus.DRAFT)) {
            throw new DomainException("Delivery must be in DRAFT status to be placed");
        }
        Objects.requireNonNull(sender);
        Objects.requireNonNull(recipient);
        Objects.requireNonNull(totalCost);
        changeStatusTo(DeliveryStatus.WAITING_FOR_ASSIGNMENT);
        this.placedAt = OffsetDateTime.now();
        registerEvent(new DeliveryPlacedEvent(this.placedAt, this.id));
    }

    public void assign(UUID courierId) {
        if (!status.canChangeTo(DeliveryStatus.WAITING_FOR_COURIER)) {
            throw new DomainException("Cannot assign delivery from status: " + status);
        }
        this.courierId = courierId;
        this.assignedAt = OffsetDateTime.now();
        changeStatusTo(DeliveryStatus.WAITING_FOR_COURIER);
    }

    public void pickUp() {
        if (!status.canChangeTo(DeliveryStatus.IN_TRANSIT_TO_RECIPIENT)) {
            throw new DomainException("Cannot pick up delivery from status: " + status);
        }
        changeStatusTo(DeliveryStatus.IN_TRANSIT_TO_RECIPIENT);
        registerEvent(new DeliveryStartedEvent(OffsetDateTime.now(), this.id));
    }

    public void markAsDelivered() {
        if (!status.canChangeTo(DeliveryStatus.DELIVERED)) {
            throw new DomainException("Cannot mark delivery as delivered from status: " + status);
        }
        this.fulfilledAt = OffsetDateTime.now();
        changeStatusTo(DeliveryStatus.DELIVERED);
        registerEvent(new DeliveryFulfilledEvent(this.fulfilledAt, this.id));
    }

    public void verifyIfCanBeEdited() {
        if (!status.equals(DeliveryStatus.DRAFT)) {
            throw new DomainException("Only deliveries in DRAFT can be edited");
        }
    }

    public Iterable<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    private void calculateTotalItems() {
        totalItems = items.stream().mapToInt(Item::getQuantity).sum();
    }

    private void changeStatusTo(DeliveryStatus newStatus) {
        if (status != null && status.canNotChangeTo(newStatus)) {
            throw new DomainException("Invalid status transition from " + status + " to " + newStatus);
        }
        this.status = newStatus;
    }

    @Data
    @Builder
    public static class PreparationDetails {
        private ContactPoint sender;
        private ContactPoint recipient;
        private BigDecimal distanceFee;
        private BigDecimal courierPayout;
        private Duration expectedDeliveryTime;
    }
}
