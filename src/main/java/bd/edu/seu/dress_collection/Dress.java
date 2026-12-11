package bd.edu.seu.dress_collection;

/** Model class holding one dress-collection record. */
public class Dress {
    private String name;
    private String type;
    private String size;
    private String color;
    private double price;
    private String details;
    private String purchaseDate;
    private int quantity;
    private String discount;
    private String customer;
    private boolean boosted;
    private String imagePath;

    public Dress(String name, String type, String size, String color, double price,
                 String details, String purchaseDate, int quantity, String discount,
                 String customer, boolean boosted, String imagePath) {
        this.name = name;
        this.type = type;
        this.size = size;
        this.color = color;
        this.price = price;
        this.details = details;
        this.purchaseDate = purchaseDate;
        this.quantity = quantity;
        this.discount = discount;
        this.customer = customer;
        this.boosted = boosted;
        this.imagePath = imagePath;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getDiscount() { return discount; }
    public void setDiscount(String discount) { this.discount = discount; }

    public String getCustomer() { return customer; }
    public void setCustomer(String customer) { this.customer = customer; }

    public boolean isBoosted() { return boosted; }
    public void setBoosted(boolean boosted) { this.boosted = boosted; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    /** Low stock warning used by the list scene (quantity below 10). */
    public boolean isLowStock() {
        return quantity < 10;
    }

    @Override
    public String toString() {
        return name + " (" + type + ", " + size + ", " + color + ") - "
                + String.format("%.2f BDT", price) + " x " + quantity;
    }
}
