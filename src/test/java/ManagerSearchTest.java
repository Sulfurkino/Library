import model.Book;
import model.Library;
import model.Reader;
import org.junit.jupiter.api.Test;
import service.BookFilters;
import service.Manager;
import service.Searcher;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ManagerSearchTest {
    @Test
    void findsNormalizedNameWithSmallestId() {
        Library library = new Library();
        library.addBook(new Book("Java", 33, 2020));
        library.addBook(new Book(" JAVA ", 7, 2021));
        Manager manager = new Manager(library);

        var actual = manager.findBookByName(" jaVA ")
                .map(Book::getId);

        assertEquals(Optional.of(7), actual);
    }

    @Test
    void missingNameReturnsEmpty() {
        Manager manager = new Manager(new Library());

        var actual = manager.findBookByName("Spring");

        assertEquals(Optional.empty(), actual);
    }

    @Test
    void shouldFilterBooksByDeadline(){
        Manager manager = new Manager(new Library());

    }

    @Test
    void searchFindsOverdueBooks(){
        Library library = new Library();
        library.addBook(new Book("Java1", 1, 2020));
        library.addBook(new Book(" JAVA2 ", 2, 2021));
        library.addBook(new Book(" JAVA3 ", 3, 2021));

        Reader reader = new Reader(1,"Pete");
        library.getReaders().put(1,reader);

        library.borrowBook(1,1, LocalDate.of(2026,11,1));
        library.borrowBook(2,1, LocalDate.of(2026,11,1));

        var actual = new Searcher(library).search(List.of(BookFilters.overdueOn(LocalDate.of(2026,11,16))),0,10);
        var expected = 2;
        assertEquals(expected,actual.getTotal());

        var actual15 = new Searcher(library).search(List.of(BookFilters.overdueOn(LocalDate.of(2026,11,15))),0,10);
        var expected15 = 0;
        assertEquals(expected15,actual15.getTotal());
    }
}
