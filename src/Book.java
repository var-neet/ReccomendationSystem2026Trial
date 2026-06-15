import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;

public class Book {
    private String author;
    private String title;
    private double averageRating;
    private String url;

    // Constructor with URL
    public Book(String author, String title, double averageRating, String url) {
        this.author = author;
        this.title = title;
        this.averageRating = averageRating;
        this.url = url;
    }

    // Constructor without URL (backward compatibility)
//    public Book(String author, String title, double averageRating) {
//        this.author = author;
//        this.title = title;
//        this.averageRating = averageRating;
//        this.url = "";
//    }

    // Getters and Setters
    public String getAuthor() { return author; }
    public String getTitle() { return title; }
    public double getAverageRating() { return this.averageRating ; }
    public void setAverageRating(double avg) { this.averageRating = avg; }
    public String getUrl() { return url; }
}