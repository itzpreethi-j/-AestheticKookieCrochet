package ecommerce.model;

public class Product {

    private String id;
    private String name;
    private String category;
    private double price;
    private int discount;
    private double rating;
    private String image;
    private String description;
    private int stock;

    private boolean featured;
    private boolean bestSeller;
    private boolean newArrival;

    public Product() {
    }

    public Product(String id, String name, String category, String image,
                   int price, int discount, double rating,
                   String description, int stock) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.image = image;
        this.price = price;
        this.discount = discount;
        this.rating = rating;
        this.description = description;
        this.stock = stock;

        this.featured = false;
        this.bestSeller = false;
        this.newArrival = false;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getDiscount() { return discount; }
    public void setDiscount(int discount) { this.discount = discount; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public double getOriginalPrice() {
        return price + (price * discount / 100.0);
    }

    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }

    public boolean isBestSeller() { return bestSeller; }
    public void setBestSeller(boolean bestSeller) { this.bestSeller = bestSeller; }

    public boolean isNewArrival() { return newArrival; }
    public void setNewArrival(boolean newArrival) { this.newArrival = newArrival; }
}