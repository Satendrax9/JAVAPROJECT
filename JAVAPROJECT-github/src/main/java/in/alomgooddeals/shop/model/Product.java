package in.alomgooddeals.shop.model;

import java.math.BigDecimal;

/**
 * IT hardware catalog item with pre-GST price, category GST rate, and available stock.
 */
public class Product {
    private Long id;
    private String name;
    private String brand;
    private String description;
    private int categoryId;
    private String categoryName;
    private BigDecimal price;      // price excluding GST
    private BigDecimal gstRate;    // percent, for example 18.00
    private int stock;
    private boolean active = true;

    public Product() { }

    public Product(Long id, String name, String brand, int categoryId,
                   BigDecimal price, int stock) {
        this.id = id;
        this.name = name;
        this.brand = brand;
        this.categoryId = categoryId;
        this.price = price;
        this.stock = stock;
    }

    public boolean isInStock(int quantity) {
        return active && stock >= quantity;
    }

    public void reduceStock(int quantity) {
        if (quantity > stock) {
            throw new IllegalArgumentException(
                "Only " + stock + " units of " + name + " available");
        }
        stock -= quantity;
    }

    // ---- getters and setters ----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public BigDecimal getGstRate() { return gstRate; }
    public void setGstRate(BigDecimal gstRate) { this.gstRate = gstRate; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
