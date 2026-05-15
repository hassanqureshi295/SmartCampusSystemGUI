package model.facility;
import java.io.Serializable;

public class Book implements Serializable{
    private String bookID;
    private String title;
    private String author;
    private boolean isAvailable;

    public Book(String bookID, String title, String author) {
        this.bookID = bookID;
        this.title = title;
        this.author = author;
        this.isAvailable = true;
    }

    public String getBookID() {
        return bookID;
    }

    public String getTitle() {
        return title;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void returnBook() {
        isAvailable = true;
    }

    public void issueBook() {
        if (isAvailable) {
            isAvailable = false;
        }
    }

    public String toString() {
        return bookID + " | " + title + " | " + author +
                " | Available: " + isAvailable;
    }

    

}