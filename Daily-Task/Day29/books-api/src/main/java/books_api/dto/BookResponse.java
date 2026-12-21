package books_api.dto;

public class BookResponse {

    private Long id;
    private String title;
    private Long authorId;
    private Double price;

    public BookResponse() {
    }

    public BookResponse(Long id, String title, Long authorId, Double price) {
        this.id = id;
        this.title = title;
        this.authorId = authorId;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public Double getPrice() {
        return price;
    }
}
