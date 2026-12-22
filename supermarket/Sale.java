package supermarket;

public class Sale {

    private int salesID;
    private String saleDate;
    private int customerID;
    private int workerID;
    private int productID;
    private int quantity;
    private double totalAmount;

    public Sale(int salesID, String saleDate, int customerID,
               int workerID, int productID, int quantity,
               double totalAmount) {

        this.salesID = salesID;
        this.saleDate = saleDate;
        this.customerID = customerID;
        this.workerID = workerID;
        this.productID = productID;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
    }

    public int getSalesID() {
        return salesID;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public int getCustomerID() {
        return customerID;
    }

    public int getWorkerID() {
        return workerID;
    }

    public int getProductID() {
        return productID;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
}