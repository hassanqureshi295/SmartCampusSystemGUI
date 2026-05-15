package model.facility;

import model.base.Facility;
import model.academic.Student;

import java.util.ArrayList;

import interfaces.Reportable;

public class Library extends Facility implements Reportable {

    private ArrayList<Book> books;
    private ArrayList<BorrowRecord> records;
    private int seatingCapacity;

    public Library(String id, String name, String location, String status,
                   double maintenanceCost, int usageFrequency, boolean isAvailable,
                   int seatingCapacity) {

        super(id, name, location, status, maintenanceCost, usageFrequency, isAvailable);

        this.books = new ArrayList<>();
        this.records = new ArrayList<>();
        this.seatingCapacity = seatingCapacity;
    }


    public void addBook(Book book) {
        if (book != null && !books.contains(book)) {
            books.add(book);
        }
    }

    public void removeBook(Book book) {
        books.remove(book);
    }

    public int getTotalBooks() {
        return books.size();
    }

    public ArrayList<Book> getBooks() {
        return new ArrayList<>(books);
    }

    public void issueBook(Book book, Student student, String issueDate) {

        if (book != null && student != null && book.isAvailable()) {

            book.issueBook();
            BorrowRecord record = new BorrowRecord(book, student, issueDate);
            records.add(record);
        }
    }

    public void returnBook(Book book, String returnDate) {

        for (BorrowRecord record : records) {

            if (record.getBook().equals(book) && !record.isReturned()) {

                record.markReturned(returnDate);
                book.returnBook();
                return;
            }
        }
    }

    public int getIssuedBooksCount() {

        int count = 0;

        for (BorrowRecord record : records) {
            if (!record.isReturned()) {
                count++;
            }
        }

        return count;
    }


    public Book searchBookByTitle(String title) {
        for (Book book : books) {
            if (book.getTitle().equalsIgnoreCase(title)) {
                return book;
            }
        }
        return null;
    }

    public void generateReport() {
        int total = books.size();
        int issued = getIssuedBooksCount();

        System.out.println("=== Library Report ===");
        System.out.println("Library: " + name);
        System.out.println("Total Books: " + total);
        System.out.println("Issued Books: " + issued);
        System.out.println("Available Books: " + (total - issued));
        System.out.println("======================");
    }

    public String getSeatingStatus(int currentVisitors) {
        int remaining = seatingCapacity - currentVisitors;

        if (remaining > 0) {
            return "Seats available: " + remaining;
        } else {
            return "Library is full";
        }
    }


    public String toString() {
        return super.toString() +
                " | Total Books: " + books.size() +
                " | Issued: " + getIssuedBooksCount() +
                " | Seats: " + seatingCapacity;
    }


}