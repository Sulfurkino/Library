package service;

import dto.SearchQuery;
import dto.SearchResult;
import model.Book;
import model.BookView;
import model.Library;
import utils.BookFilters;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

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

        List<Predicate<Book>> filters = new ArrayList<>();

        if (searchQuery.namePart() != null) {
            String name = searchQuery.namePart();

            if (!name.isEmpty()) {
                filters.add(BookFilters.nameContains(name));
            }
        }

        if (searchQuery.minYear() != null) {
            filters.add(BookFilters.yearFrom(searchQuery.minYear()));
        }

        if (searchQuery.maxYear() != null ) {
            filters.add(BookFilters.yearTo(searchQuery.maxYear()));
        }

        if (searchQuery.isAvailable() != null ) {
            filters.add(BookFilters.available(searchQuery.isAvailable()));
        }

        if (searchQuery.deadline() != null){
            filters.add(BookFilters.overdueOn(searchQuery.deadline()));
        }

        return search(filters, searchQuery.page(), searchQuery.pageSize());
    }

    public SearchResult search(List<Predicate<Book>> filters, int page, int pageSize){
        if (page < 0 || pageSize <= 0) {
            throw new IllegalArgumentException("Некорректный номер или размер страницы");
        }
        List<Book> resultList = new ArrayList<>(library.getAllBooks());

        resultList = resultList.stream()
                .filter(book -> filters.stream()
                        .allMatch(filter -> filter.test(book)))
                .collect(Collectors.toCollection(ArrayList::new));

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
}
