package supermarket;

public class Inventory {

private int productID;
private int warehouseID;
private int quantity;
private int minStockLevel;
private String lastUpdated;

public Inventory(int productID, int warehouseID,
                 int quantity, int minStockLevel,
                 String lastUpdated) {

    this.productID = productID;
    this.warehouseID = warehouseID;
    this.quantity = quantity;
    this.minStockLevel = minStockLevel;
    this.lastUpdated = lastUpdated;
}

public int getProductID() {
    return productID;
}

public int getWarehouseID() {
    return warehouseID;
}

public int getQuantity() {
    return quantity;
}

public int getMinStockLevel() {
    return minStockLevel;
}

public String getLastUpdated() {
    return lastUpdated;
}

}
