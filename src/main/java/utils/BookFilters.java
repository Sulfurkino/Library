package utils;

import model.Book;

import java.time.LocalDate;
import java.util.function.Predicate;

public class BookFilters {
    public static Predicate<Book> nameContains(String name){
        return book -> book.getBookName()
                .toLowerCase()
                .contains(name.toLowerCase().trim());
    };
    public static Predicate<Book> yearFrom(int year){
        return book -> book.getPublishYear() >= year;
    };
    public static Predicate<Book> yearTo(int year){
        return book -> book.getPublishYear() <= year;
    };
    public static Predicate<Book> available(boolean isAvailable){
        return book -> isAvailable == book.isAvailable();
    };
    public static Predicate<Book> overdueOn(LocalDate today){
        return book -> book.getDueDate() != null && book.getDueDate().isBefore(today);
    }
}
