
/*Product shrouk*/



public class Product {


    private String productCode;
    private String name;
    private String description;
    private double price;
    private int availableQuantity;
    private String categoryId;

    // Constructor initialize product data
    //We used setters inside the constructor to apply validation when creating a new Product object and make sure that the data is valid
    public Product(String productCode, String name, String description, double price, int availableQuantity, String categoryId) {
        this.productCode = productCode;
        setName(name);
        setDescription(description);
        setPrice(price);
        setAvailableQuantity(availableQuantity);
        setCategoryId(categoryId);
    }

    // Getters

    public String getProductCode() { return productCode; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public int getAvailableQuantity() { return availableQuantity; }
    public String getCategoryId() { return categoryId; }

    // Setters with validation
    // بنراجع البيانات قبل ما نخزنها

    public void setName(String name) {
        if (name == null || name.trim().isEmpty() || name.contains(",")) {
            throw new IllegalArgumentException(
                    "Product name must not be empty or contain a comma");
        }
        this.name = name.trim();
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty() || description.contains(",")) {
            throw new IllegalArgumentException(
                    "Description must not be empty or contain a comma");
        }
        this.description = description.trim();
    }

    public void setPrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero");
        }
        this.price = price;
    }

    public void setAvailableQuantity(int availableQuantity) {
        if (availableQuantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        this.availableQuantity = availableQuantity;
    }

    // Change the product category
    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    // Stock management

    // Check if the requested quantity is available
    public boolean hasEnoughStock(int quantity) {
        return quantity > 0 && quantity <= availableQuantity;
    }

    // Decrease stock only if there is enough quantity
    public boolean decreaseQuantity(int quantity) {
        if (!hasEnoughStock(quantity)) {
            return false;
        }
        availableQuantity -= quantity;
        return true;
    }

    // Add quantity to the available stock
    public void increaseQuantity(int quantity) {
        if (quantity > 0) {
            availableQuantity += quantity;
        }
    }

    // Convert product data into one line to save in the file
    // P001,Laptop,Gaming laptop,15000.0,10,C01
    public String toFileLine() {
        return productCode + "," + name + "," + description + "," + price + "," + availableQuantity + "," + categoryId;
    }

    // Display all product details
    public String displayProductDetails() {
        return "Code: " + productCode + "\nName: " + name + "\nDescription: " + description
                + "\nPrice: " + price
                + "\nAvailable: " + availableQuantity
                + "\nCategory: " + categoryId;
    }

    // Return product details as a String
    @Override
    public String toString() {
        return displayProductDetails();
    }
}
