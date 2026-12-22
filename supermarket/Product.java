package supermarket;

public class Product {

    private int productID;
    private String name;
    private double price;
    private int categoryID;
    private int supplierID;

    public Product(int productID, String name, double price) {
        this.productID  = productID;
        this.name       = name;
        this.price      = price;
    }

    public Product(int productID, String name, double price,
                   int categoryID, int supplierID) {
        this.productID  = productID;
        this.name       = name;
        this.price      = price;
        this.categoryID = categoryID;
        this.supplierID = supplierID;
    }

    public int    getProductID()  { return productID;  }
    public String getName()       { return name;        }
    public double getPrice()      { return price;       }
    public int    getCategoryID() { return categoryID;  }
    public int    getSupplierID() { return supplierID;  }
}
