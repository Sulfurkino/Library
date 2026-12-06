import model.Book;
import model.Library;
import model.Reader;
import org.junit.jupiter.api.Test;
import service.Manager;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ManagerOverdueTest {
    @Test
    public void overdueStartsNextDay(){
        Library library = new Library();
        Manager manager = new Manager(library);
        library.addBook(new Book(" JAVA ", 7, 2021));
        Reader reader = new Reader(1,"Pete");

        library.addReader(reader);

        library.borrowBook(7,1, LocalDate.of(2026,11,1));

        var expectedOn15 = manager.getOverdueBookIds(LocalDate.of(2026,11,15));
        var actual = List.of();

        assertEquals(expectedOn15,actual);

        var expectedOn16 = manager.getOverdueBookIds(LocalDate.of(2026,11,16));
        var actual1 = List.of(7);

        assertEquals(expectedOn16,actual1);
    }
}
