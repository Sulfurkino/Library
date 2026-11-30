package service;

import model.Book;
import model.BorrowedBookStat;
import model.Library;
import model.Reader;

import java.util.ArrayList;
import java.util.Map;
import java.util.TreeMap;

public class BorrowStats {
    private final Library library;

    public  BorrowStats(Library library){
        this.library = library;
    }

    public Map<Integer, Map<String, BorrowedBookStat>> getBorrowedStats() {

        Map<Integer, Map<String, BorrowedBookStat>> result = new TreeMap<>();

        for (Reader reader : library.getReaders().values()) {
            for (Book book : reader.getBooks()) {

                int decade = (book.getPublishYear() / 10) * 10;

                result.putIfAbsent(decade, new TreeMap<>());

                Map<String, BorrowedBookStat> books = result.get(decade);

                BorrowedBookStat stat = books.get(book.getBookName());

                if (stat == null) {
                    stat = new BorrowedBookStat(
                            0,
                            new ArrayList<>()
                    );
                    books.put(book.getBookName(), stat);
                }

                stat.setCount(stat.getCount() + 1);

                if (!stat.getReaderNames().contains(reader.getName())) {
                    stat.getReaderNames().add(reader.getName());
                }
            }
        }

        for (Map<String, BorrowedBookStat> books : result.values()) {
            for (BorrowedBookStat stat : books.values()) {
                stat.getReaderNames().sort(String::compareTo);
            }
        }

        return result;
    }
}
