package supermarket;

public class BakeryProduction {

    private int productionID;
    private int productID;
    private String productionDate;
    private int quantity;
    private int estimatedDemand;
    private int wasteQuantity;

    public BakeryProduction(int productionID, int productID,
                            String productionDate,
                            int quantity,
                            int estimatedDemand,
                            int wasteQuantity) {

        this.productionID = productionID;
        this.productID = productID;
        this.productionDate = productionDate;
        this.quantity = quantity;
        this.estimatedDemand = estimatedDemand;
        this.wasteQuantity = wasteQuantity;
    }

    public int getProductionID() {
        return productionID;
    }

    public int getProductID() {
        return productID;
    }

    public String getProductionDate() {
        return productionDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getEstimatedDemand() {
        return estimatedDemand;
    }

    public int getWasteQuantity() {
        return wasteQuantity;
    }
}