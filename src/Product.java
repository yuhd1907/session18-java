import java.sql.Date;

public class Product {
    private int id;
    private String name;
    private float price;
    private String title;
    private Date createdDate;
    private String catalog;
    private boolean status;

    public Product() {}

    public Product(String name, float price, String title, Date createdDate, String catalog, boolean status) {
        this.name = name;
        this.price = price;
        this.title = title;
        this.createdDate = createdDate;
        this.catalog = catalog;
        this.status = status;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public float getPrice() { return price; }
    public void setPrice(float price) { this.price = price; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Date getCreatedDate() { return createdDate; }
    public void setCreatedDate(Date createdDate) { this.createdDate = createdDate; }
    public String getCatalog() { return catalog; }
    public void setCatalog(String catalog) { this.catalog = catalog; }
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
}