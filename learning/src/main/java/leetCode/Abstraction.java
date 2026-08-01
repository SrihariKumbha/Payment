package leetCode;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Abstraction {
    public record Book(String title, String author, int publicationYear, String isbn) {}
    private final List<Book> books = new ArrayList<>();

    // Method to add a book to the library
    public void addBook(Book book) {
        books.add(book);
    }

    // Method to list all books in the library
    public void listBooks() {
        for (Book book : books) {
            System.out.println(book);
        }
    }

    public static void main(String[] args) {
        Abstraction library = new Abstraction();

        // Creating book records
        Book book1 = new Book("Effective Java", "Joshua Bloch", 2017, "978-0134686097");
        Book book2 = new Book("Clean Code", "Robert C. Martin", 2008, "978-0136083238");

        // Adding books to the library
        library.addBook(book1);
        library.addBook(book2);

        // Listing all books
        System.out.println("Books in the library:");
        library.listBooks();
    }
}

//Below code will tell u why we use record



class Library {

    // Traditional class to represent a Book
    public static class Book {
        private final String title;
        private final String author;
        private final int publicationYear;
        private final String isbn;

        // Constructor
        public Book(String title, String author, int publicationYear, String isbn) {
            this.title = title;
            this.author = author;
            this.publicationYear = publicationYear;
            this.isbn = isbn;
        }

        // Getters
        public String getTitle() {
            return title;
        }

        public String getAuthor() {
            return author;
        }

        public int getPublicationYear() {
            return publicationYear;
        }

        public String getIsbn() {
            return isbn;
        }

        // Override equals() for comparing Book objects
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Book book)) return false;
            return publicationYear == book.publicationYear &&
                    title.equals(book.title) &&
                    author.equals(book.author) &&
                    isbn.equals(book.isbn);
        }

        // Override hashCode() for hash-based collections
        @Override
        public int hashCode() {
            return Objects.hash(title, author, publicationYear, isbn);
        }

        // Override toString() for a readable representation
        @Override
        public String toString() {
            return "Book{" +
                    "title='" + title + '\'' +
                    ", author='" + author + '\'' +
                    ", publicationYear=" + publicationYear +
                    ", isbn='" + isbn + '\'' +
                    '}';
        }
    }

    private final List<Book> books = new ArrayList<>();

    // Method to add a book to the library
    public void addBook(Book book) {
        books.add(book);
    }

    // Method to list all books in the library
    public void listBooks() {
        for (Book book : books) {
            System.out.println(book);
        }
    }

    public static void main(String[] args) {
        Library library = new Library();

        // Creating book instances
        Book book1 = new Book("Effective Java", "Joshua Bloch", 2017, "978-0134686097");
        Book book2 = new Book("Clean Code", "Robert C. Martin", 2008, "978-0136083238");

        // Adding books to the library
        library.addBook(book1);
        library.addBook(book2);

        // Listing all books
        System.out.println("Books in the library:");
        library.listBooks();
    }
}


/*
Set<Book> library = new HashSet<>();
Book book1 = new Book("Effective Java", "Joshua Bloch", 2017, "978-0134686097");
Book book2 = new Book("Effective Java", "Joshua Bloch", 2017, "978-0134686097");

// Adding the first book
library.add(book1); // No comparison needed, added successfully.

// Attempting to add the second book
boolean wasAdded = library.add(book2); // equals() will be called here
// This will return false if book1 and book2 are considered equal; book2 will not be added.
*/


