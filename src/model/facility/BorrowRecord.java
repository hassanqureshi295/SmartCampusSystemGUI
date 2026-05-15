package model.facility;
import model.academic.*;


public class BorrowRecord implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private Book book;
    private Student student;
    private String issueDate;
    private String returnDate;
    private boolean returned;

    public BorrowRecord(Book book, Student student, String issueDate){
        this.book = book;
        this.student =  student;
        this.issueDate = issueDate;
        this.returned = false;
    }

    public Book getBook() {
        return book;
    }

    public Student getStudent() {
        return student;
    }

    public boolean isReturned(){
        return returned;
    }

    public void markReturned(String returnDate){
        this.returnDate = returnDate;
        this.returned = true;
    }

    // public String toString() {
    //     return book.getTitle() +
    //             " | Student: " + student.getName() +
    //             " | Issued: " + issueDate +
    //             " | Returned: " + (returned ? returnDate : "Not yet");
    // }
}
