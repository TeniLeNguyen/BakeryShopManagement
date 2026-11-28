package dto;

public class OrderDetail {
    private int orderId;
    private int cakeId;
    private String cakeName;
    private int quantity;
    private double unitPrice;

    public OrderDetail() {
    }

    public OrderDetail(int orderId, int cakeId, String cakeName, int quantity, double unitPrice) {
        this.orderId = orderId;
        this.cakeId = cakeId;
        this.cakeName = cakeName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getCakeId() { return cakeId; }
    public void setCakeId(int cakeId) { this.cakeId = cakeId; }

    public String getCakeName() { return cakeName; }
    public void setCakeName(String cakeName) { this.cakeName = cakeName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}
