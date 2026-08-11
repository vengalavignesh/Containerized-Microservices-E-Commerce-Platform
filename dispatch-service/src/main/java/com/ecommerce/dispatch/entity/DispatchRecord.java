package com.ecommerce.dispatch.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dispatch_records")
public class DispatchRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderNumber;

    private String deliveryStatus;

    private String trackingId;

    public DispatchRecord() {
    }

    public DispatchRecord(String orderNumber, String deliveryStatus, String trackingId) {
        this.orderNumber = orderNumber;
        this.deliveryStatus = deliveryStatus;
        this.trackingId = trackingId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getTrackingId() {
        return trackingId;
    }

    public void setTrackingId(String trackingId) {
        this.trackingId = trackingId;
    }

    @Override
    public String toString() {
        return "DispatchRecord{" +
                "id=" + id +
                ", orderNumber='" + orderNumber + '\'' +
                ", deliveryStatus='" + deliveryStatus + '\'' +
                ", trackingId='" + trackingId + '\'' +
                '}';
    }
}
