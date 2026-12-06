import model.Book;
import model.Library;
import model.Reader;
import org.junit.jupiter.api.Test;
import service.Manager;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class ManagerHistoryTest {

    @Test
    public void historyKeepsEachReaderOnce() {
        Library library = new Library();
        Manager manager = new Manager(library);
        library.addBook(new Book(" JAVA ", 7, 2021));
        Reader reader02 = new Reader(2, "Pete");
        Reader reader09 = new Reader(9, "Pete");

        library.addReader(reader02);
        library.addReader(reader09);

        library.borrowBook(7, 2, LocalDate.of(2026, 11, 1));
        library.returnBook(7, 2);
        library.borrowBook(7, 2, LocalDate.of(2026, 11, 1));
        library.returnBook(7, 2);

        library.borrowBook(7, 9);

        Map<Integer, List<Integer>> expected = Map.of(
                7, List.of(2, 9)
        );
        var actual = manager.getBookReadersHistory();

        assertEquals(expected, actual);
    }

    @Test
    public void readerHistoryKeepsOrderAndRepeats() {
        Library library = new Library();
        Manager manager = new Manager(library);
        library.addBook(new Book("7", 7, 2021));
        library.addBook(new Book("33", 33, 2021));
        Reader reader02 = new Reader(2, "Pete");
        library.addReader(reader02);

        library.borrowBook(33, 2, LocalDate.of(2026, 11, 1));
        library.returnBook(33, 2);
        library.borrowBook(7, 2, LocalDate.of(2026, 11, 1));
        library.returnBook(7, 2);
        library.borrowBook(33, 2,LocalDate.of(2026, 11, 2));

        var expected = List.of("33","7","33");
        var actual = manager.getReaderHistoryBooks(2);

        assertEquals(expected,actual);
    }
}
