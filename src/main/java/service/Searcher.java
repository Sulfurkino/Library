package service;

import dto.SearchResult;
import model.Book;
import model.BookView;
import model.Library;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class Searcher {
    private final Library library;

    public SearchResult search(
            String namePart,
            Integer minYear,
            Integer maxYear,
            Boolean isAvailable,
            int page,
            int pageSize) {

        if (page < 0 || pageSize <= 0) {
            throw new IllegalArgumentException("Некорректный номер или размер страницы");
        }

        if (minYear != null && maxYear != null
                && minYear > maxYear) {
            throw new IllegalArgumentException("Минимальный год больше максимального");
        }

        List<Book> resultList = new ArrayList<>(library.getAllBooks());

        if (namePart != null) {
            String name = namePart.trim().toLowerCase();

            if (!name.isEmpty()) {
                resultList = resultList.stream()
                        .filter(book -> book.getBookName()
                                .toLowerCase()
                                .contains(name))
                        .toList();
            }
        }

        if (minYear != null) {
            resultList = resultList.stream()
                    .filter(book -> book.getPublishYear() >= minYear)
                    .toList();
        }

        if (maxYear != null ) {
            resultList = resultList.stream()
                    .filter(book -> book.getPublishYear() <= maxYear)
                    .toList();
        }

        if (isAvailable != null ) {
            boolean available = isAvailable;

            resultList = resultList.stream()
                    .filter(book -> book.isAvailable() == available)
                    .toList();
        }

        resultList = new ArrayList<>(resultList);

        resultList.sort(
                Comparator.comparingInt(Book::getPublishYear)
                        .reversed()
                        .thenComparing(Book::getBookName)
                        .thenComparingInt(Book::getId)
        );

        int total = resultList.size();

        int from = page * pageSize;

        if (from >= total) {
            return new SearchResult(new ArrayList<>(), total);
        }

        int to = Math.min(from + pageSize, total);

        List<BookView> books = resultList.subList(from, to).stream()
                .map(book -> new BookView(
                        book.getPublishYear(),
                        book.getBookName(),
                        book.getId(),
                        book.isAvailable()
                ))
                .toList();

        return new SearchResult(books, total);
    }

    public Searcher(Library library) {
        this.library = library;
    }
}
