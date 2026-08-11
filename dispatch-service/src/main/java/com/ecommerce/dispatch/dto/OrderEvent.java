package com.ecommerce.dispatch.dto;

public class OrderEvent {

    private String orderNumber;
    private Long itemId;
    private int quantity;

    public OrderEvent() {
    }

    public OrderEvent(String orderNumber, Long itemId, int quantity) {
        this.orderNumber = orderNumber;
        this.itemId = itemId;
        this.quantity = quantity;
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

    @Override
    public String toString() {
        return "OrderEvent{" +
                "orderNumber='" + orderNumber + '\'' +
                ", itemId=" + itemId +
                ", quantity=" + quantity +
                '}';
    }
}
