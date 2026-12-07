package checks;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.TreeMap;

/**
 * Готовый «чужой» сервис со сведениями о книгах. Это не часть Library: представь, что его написал кто-то другой.
 * Положи файл в src/test/java/checks и не меняй.
 *
 * Запусти main зелёным треугольником. Сервер слушает http://localhost:8080, пока не остановишь его красным квадратом.
 *   GET /books/1    → 200 и сведения о книге
 *   GET /books/99   → 404: такой книги нет
 *   GET /books/abc  → 400: номер должен быть числом
 *   GET /books/500  → 500: «сломанная» книга, чтобы посмотреть на ошибку сервера
 * Каждый запрос сервер печатает в свою консоль.
 */
public class BookServer {
    private static final Map<Integer, String> BOOKS = new TreeMap<>(Map.of(
            1, "{\"id\":1,\"title\":\"Мастер и Маргарита\",\"author\":\"Михаил Булгаков\",\"year\":1967}",
            2, "{\"id\":2,\"title\":\"Нос\",\"author\":\"Николай Гоголь\",\"year\":1836}",
            3, "{\"id\":3,\"title\":\"Шинель\",\"author\":\"Николай Гоголь\",\"year\":1842}"));

    private final HttpServer server;
    private final boolean talks;
    private volatile String lastRequest = "";

    private BookServer(int port, boolean talks) throws IOException {
        this.talks = talks;
        this.server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        this.server.createContext("/", this::answer);
        this.server.start();
    }

    public static void main(String[] args) throws IOException {
        BookServer bookServer = new BookServer(8080, true);
        System.out.println("Сервис книг слушает " + bookServer.url());
        System.out.println("Открой в браузере " + bookServer.url() + "/books/1");
        System.out.println("Остановить: красный квадрат.");
    }

    /** Для проверок: сервер на свободном порту, в консоль не пишет. Порт 0 — «выбери любой свободный». */
    public static BookServer start(int port) throws IOException {
        return new BookServer(port, false);
    }

    public int port() {
        return server.getAddress().getPort();
    }

    public String url() {
        return "http://localhost:" + port();
    }

    /** Последний запрос, который пришёл на сервер: метод, путь и заголовок Accept. */
    public String lastRequest() {
        return lastRequest;
    }

    public void stop() {
        server.stop(0);
    }

    private void answer(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String accept = exchange.getRequestHeaders().getFirst("Accept");
        lastRequest = method + " " + path + " Accept=" + accept;

        int status;
        String body;
        if (!method.equals("GET")) {
            status = 405;
            body = error("сервис понимает только GET");
        } else if (!path.startsWith("/books/")) {
            status = 404;
            body = error("такого адреса нет, попробуй /books/1");
        } else {
            String idText = path.substring("/books/".length());
            Integer id = number(idText);
            if (id == null) {
                status = 400;
                body = error("номер книги должен быть числом, а пришло: " + idText);
            } else if (id == 500) {
                status = 500;
                body = error("сервис сломался, попробуй позже");
            } else if (!BOOKS.containsKey(id)) {
                status = 404;
                body = error("книги " + id + " нет");
            } else {
                status = 200;
                body = BOOKS.get(id);
            }
        }

        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
        if (talks) {
            System.out.println(method + " " + path + " → " + status);
        }
    }

    private static Integer number(String text) {
        try {
            return Integer.valueOf(text);
        } catch (NumberFormatException notNumber) {
            return null;
        }
    }

    private static String error(String message) {
        return "{\"error\":\"" + message + "\"}";
    }
}
