package service;

import dto.SearchQuery;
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

    public Searcher(Library library) {
        this.library = library;
    }

    public SearchResult search(SearchQuery searchQuery) {

        if (searchQuery.page() < 0 || searchQuery.pageSize() <= 0) {
            throw new IllegalArgumentException("Некорректный номер или размер страницы");
        }

        if (searchQuery.minYear() != null && searchQuery.maxYear() != null
                && searchQuery.minYear() > searchQuery.maxYear()) {
            throw new IllegalArgumentException("Минимальный год больше максимального");
        }

        List<Book> resultList = new ArrayList<>(library.getAllBooks());

        if (searchQuery.namePart() != null) {
            String name = searchQuery.namePart().trim().toLowerCase();

            if (!name.isEmpty()) {
                resultList = resultList.stream()
                        .filter(book -> book.getBookName()
                                .toLowerCase()
                                .contains(name))
                        .toList();
            }
        }

        if (searchQuery.minYear() != null) {
            resultList = resultList.stream()
                    .filter(book -> book.getPublishYear() >= searchQuery.minYear())
                    .toList();
        }

        if (searchQuery.maxYear() != null ) {
            resultList = resultList.stream()
                    .filter(book -> book.getPublishYear() <= searchQuery.maxYear())
                    .toList();
        }

        if (searchQuery.isAvailable() != null ) {
            boolean available = searchQuery.isAvailable();

            resultList = resultList.stream()
                    .filter(book -> book.isAvailable() == available)
                    .toList();
        }

        if (searchQuery.deadline() != null){
            resultList = resultList.stream()
                    .filter(book -> book.getDueDate().isAfter(searchQuery.deadline()))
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

        int from = searchQuery.page() * searchQuery.pageSize();

        if (from >= total) {
            return new SearchResult(new ArrayList<>(), total);
        }

        int to = Math.min(from + searchQuery.pageSize(), total);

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


}
