import service.BookInfoClient;

import java.io.IOException;

public class BookInfoMain {
    public static void main(String[] args) throws IOException, InterruptedException {
        BookInfoClient bookInfoClient = new BookInfoClient("http://localhost:8080");

        System.out.println(bookInfoClient.find(1));
        System.out.println(bookInfoClient.find(100));

    }
}
