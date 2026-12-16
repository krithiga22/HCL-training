package books_api.model;

public class Book {

    private Long id;
    private String title;
    private Long authorId;
    private Double price;

    public Book() {
    }

    public Book(Long id, String title, Long authorId, Double price) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
