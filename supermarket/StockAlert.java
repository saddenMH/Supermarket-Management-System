package supermarket;

public class StockAlert {

    private int alertID;
    private int productID;
    private int warehouseID;
    private String alertDate;
    private String message;

    public StockAlert(int alertID, int productID, int warehouseID,
                String alertDate, String message) {

        this.alertID = alertID;
        this.productID = productID;
        this.warehouseID = warehouseID;
        this.alertDate = alertDate;
        this.message = message;
    }

    public int getAlertID() {
        return alertID;
    }

    public int getProductID() {
        return productID;
    }

    public int getWarehouseID() {
        return warehouseID;
    }

    public String getAlertDate() {
        return alertDate;
    }

    public String getMessage() {
        return message;
    }
}