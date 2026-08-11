package com.ecommerce.inventory.dto;

public class DispatchEvent {

    private String orderNumber;
    private Long itemId;
    private int quantity;
    private String status;

    public DispatchEvent() {
    }

    public DispatchEvent(String orderNumber, Long itemId, int quantity, String status) {
        this.orderNumber = orderNumber;
        this.itemId = itemId;
        this.quantity = quantity;
        this.status = status;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "DispatchEvent{" +
                "orderNumber='" + orderNumber + '\'' +
                ", itemId=" + itemId +
                ", quantity=" + quantity +
                ", status='" + status + '\'' +
                '}';
    }
}
