package org.kursach.statement.action;

import org.kursach.connection.ConnectionManager;
import org.kursach.statement.dao.AuthorDao;
import org.kursach.statement.dao.BookDao;
import org.kursach.statement.dao.ShopBookDao;
import org.kursach.statement.dao.ShopDao;
import org.kursach.statement.model.Author;
import org.kursach.statement.model.Book;
import org.kursach.statement.model.Shop;
import org.kursach.statement.model.ShopBook;
import org.kursach.utils.InputManager;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.logging.Logger;
import java.util.*;
import java.util.logging.Logger;

public class StatementAction {
    private static final Logger logger = Logger.getLogger(StatementAction.class.getName());
    AuthorDao authorDao = new AuthorDao();
    BookDao bookDao = new BookDao();
    ShopDao shopDao = new ShopDao();
    ShopBookDao shopBookDao = new ShopBookDao();

    public void deleteAllInfo() {
        System.out.print("Подтвердите удаление всей информации (y / Y): ");
        final String choice = InputManager.getNextLine();
        if (!choice.equals("Y") && !choice.equals("y")) {
            System.out.println("Удаление было отменено!");
            return;
        }
        try {
            shopBookDao.clearTable();
            bookDao.clearTable();
            authorDao.clearTable();
            shopDao.clearTable();
            System.out.println("Информация из таблиц была успешно удалена!");
        } catch (RuntimeException e) {
            logger.severe("При удалении информации из таблиц ошибка: " + e.getMessage());
        }
    }

    public void addDefaultInfo() {
        try {
            if (authorDao.getCount() != 0 || bookDao.getCount() != 0 ||
                    shopDao.getCount() != 0 || shopBookDao.getCount() != 0) {
                System.out.println("Таблицы не пусты. Вставка информации по умолчанию невозможна!");
                return;
            }
            List<Author> authors = getDefaultAuthors();
            for (Author author: authors) {
                authorDao.insert(author);
            }
            authors = authorDao.getAll();
            List<Book> books = getDefaultBooks(authors);
            for (Book book: books) {
                bookDao.insert(book);
            }
            books = bookDao.getAll();
            List<Shop> shops = getDefaultShops();
            for (Shop shop: shops) {
                shopDao.insert(shop);
            }
            shops = shopDao.getAll();
            List<ShopBook> shopBooks = getDefaultShopBooks(shops, books);
            for (ShopBook shopBook: shopBooks) {
                shopBookDao.insert(shopBook);
            }
            System.out.println("Информация по умолчанию вставлена успешно!");
        } catch (RuntimeException e) {
            logger.severe("При добавлении информации в таблицы возникла ошибка: " +
                    e.getMessage());
        }
    }

    public void getAllInfo() {
        try {
            // Задание 1: Выборка по всем таблицам
            selectAllTables();

            // Задание 2: Выборка по авторам с сортировкой
            selectAuthorsSorted();

            // Задание 3: Выборка по книгам, изданным после 1870 года
            selectBooksPublishedAfterYear(1870);

            // Задание 4: Обновить название случайной книги в магазине "Белкнига"
            updateRandomBookTitleInShop("Белкнига");

            // Задание 5: Выборка книг, фамилия автора которых начинается на 'Т'
            selectBooksByAuthorLastNameInitial('Т');

            // Задание 6: Обновить имя авторов, чьи книги есть в "Букинисте"
            updateAuthorNamesInShop("Букинист");

            // Задание 7: Группировка книг по авторам с подсчётом количества
            countBooksByAuthor();

        } catch (RuntimeException e) {
            logger.severe("Произошла ошибка при выполнении запросов: " + e.getMessage());
        }
    }

    private void selectAllTables() {
        System.out.println("\n--- [Задание 1: Выборка по всем таблицам] ---");
        System.out.println("\n[Авторы]");
        authorDao.getAll().forEach(System.out::println);
        System.out.println("\n[Книги]");
        bookDao.getAll().forEach(System.out::println);
        System.out.println("\n[Магазины]");
        shopDao.getAll().forEach(System.out::println);
        System.out.println("\n[Книги в магазинах]");
        shopBookDao.getAll().forEach(System.out::println);
    }

    private void selectAuthorsSorted() {
        System.out.println("\n--- [Задание 2: Авторы, отсортированные по имени и фамилии] ---");
        String query = "SELECT * FROM authors ORDER BY first_name, last_name";
        try (Statement stmt = ConnectionManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getLong("id") +
                                ", Имя: " + rs.getString("first_name") +
                                ", Фамилия: " + rs.getString("last_name")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void selectBooksPublishedAfterYear(int year) {
        System.out.println("\n--- [Задание 3: Книги, изданные после " + year + " года] ---");
        String query = "SELECT * FROM books WHERE year_of_publication > " + year + " ORDER BY year_of_publication";
        try (Statement stmt = ConnectionManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                System.out.println(
                        "ID: " + rs.getLong("id") +
                                ", Название: " + rs.getString("title") +
                                ", Год: " + rs.getInt("year_of_publication")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateRandomBookTitleInShop(String shopName) {
        System.out.println("\n--- [Задание 4: Обновление названия случайной книги в магазине '" + shopName + "'] ---");
        String selectQuery = "SELECT b.id, b.title FROM books b " +
                "JOIN shops_books sb ON b.id = sb.book_id " +
                "JOIN shops s ON sb.shop_id = s.id " +
                "WHERE s.name = '" + shopName + "'";
        List<Long> bookIds = new ArrayList<>();
        try (Statement stmt = ConnectionManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(selectQuery)) {
            while (rs.next()) {
                bookIds.add(rs.getLong("id"));
            }
            if (!bookIds.isEmpty()) {
                long randomBookId = bookIds.get(new Random().nextInt(bookIds.size()));
                String newTitle = "Обновленное название " + new Random().nextInt(1000);
                String updateQuery = "UPDATE books SET title = '" + newTitle + "' WHERE id = " + randomBookId;
                stmt.executeUpdate(updateQuery);
                System.out.println("Книга с ID " + randomBookId + " обновлена. Новое название: " + newTitle);
            } else {
                System.out.println("В магазине '" + shopName + "' нет книг для обновления.");
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void selectBooksByAuthorLastNameInitial(char letter) {
        System.out.println("\n--- [Задание 5: Книги авторов, чья фамилия начинается на '" + letter + "'] ---");
        String query = "SELECT b.title, a.first_name, a.last_name FROM books b " +
                "JOIN authors a ON b.author_id = a.id " +
                "WHERE a.last_name LIKE '" + letter + "%'";
        try (Statement stmt = ConnectionManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                System.out.println(
                        "Книга: " + rs.getString("title") +
                                ", Автор: " + rs.getString("first_name") + " " + rs.getString("last_name")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void updateAuthorNamesInShop(String shopName) {
        System.out.println("\n--- [Задание 6: Обновление имени авторов в магазине '" + shopName + "'] ---");
        String newFirstName = "Иван";
        String query = "UPDATE authors SET first_name = '" + newFirstName + "' WHERE id IN (" +
                "SELECT DISTINCT b.author_id FROM books b " +
                "JOIN shops_books sb ON b.id = sb.book_id " +
                "JOIN shops s ON sb.shop_id = s.id " +
                "WHERE s.name = '" + shopName + "')";
        try (Statement stmt = ConnectionManager.getConnection().createStatement()) {
            int updatedRows = stmt.executeUpdate(query);
            System.out.println("Обновлено " + updatedRows + " авторов. Новое имя: " + newFirstName);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private void countBooksByAuthor() {
        System.out.println("\n--- [Задание 7: Количество книг для каждого автора] ---");
        String query = "SELECT a.first_name, a.last_name, (SELECT COUNT(*) FROM books WHERE author_id = a.id) as book_count " +
                "FROM authors a";
        try (Statement stmt = ConnectionManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                System.out.println(
                        "Автор: " + rs.getString("first_name") + " " + rs.getString("last_name") +
                                ", Количество книг: " + rs.getInt("book_count")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }




    private List<Author> getDefaultAuthors() {
        List<Author> authors = new ArrayList<>();
        authors.add(new Author("Лев", "Толстой"));
        authors.add(new Author("Фёдор", "Достоевский"));
        authors.add(new Author("Александр", "Пушкин"));
        authors.add(new Author("Антон", "Чехов"));
        return authors;
    }
    private List<Book> getDefaultBooks(List<Author> authors) {
        List<Book> books = new ArrayList<>();
        books.add(new Book(
                "Война и мир",
                authors.stream().filter(x ->
                        x.getLastName().equals("Толстой")).findFirst().orElseThrow().getId(),
                1869
        ));
        books.add(new Book(
                "Анна Каренина",
                authors.stream().filter(x ->
                        x.getLastName().equals("Толстой")).findFirst().orElseThrow().getId(),
                1877
        ));
        books.add(new Book(
                "Преступление и наказание",
                authors.stream().filter(x ->
                        x.getLastName().equals("Достоевский")).findFirst().orElseThrow().getId(),
                1866
        ));
        books.add(new Book(
                "Идиот",
                authors.stream().filter(x ->
                        x.getLastName().equals("Достоевский")).findFirst().orElseThrow().getId(),
                1869
        ));
        books.add(new Book(
                "Евгений Онегин",
                authors.stream().filter(x ->
                        x.getLastName().equals("Пушкин")).findFirst().orElseThrow().getId(),
                1833
        ));
        books.add(new Book(
                "Капитанская дочка",
                authors.stream().filter(x ->
                        x.getLastName().equals("Пушкин")).findFirst().orElseThrow().getId(),
                1836
        ));
        books.add(new Book(
                "Чайка",
                authors.stream().filter(x ->
                        x.getLastName().equals("Чехов")).findFirst().orElseThrow().getId(),
                1896
        ));
        books.add(new Book(
                "Вишнёвый сад",
                authors.stream().filter(x ->
                        x.getLastName().equals("Чехов")).findFirst().orElseThrow().getId(),
                1904
        ));
        return books;
    }
    private List<Shop> getDefaultShops() {
        List<Shop> shops = new ArrayList<>();
        shops.add(new Shop(
                "Белкнига",
                "проспект Независимости, 14"
        ));
        shops.add(new Shop(
                "Букинист",
                "проспект Независимости, 53"
        ));
        shops.add(new Shop(
                "Oz",
                "улица Сурганова, 21"
        ));
        return shops;
    }
    private List<ShopBook> getDefaultShopBooks(List<Shop> shops, List<Book> books) {
        List<ShopBook> shopBooks = new ArrayList<>();
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Белкнига")).findFirst().orElseThrow().getId(),
                books.stream().filter(x -> x.getTitle().equals("Война и мир")).findFirst().orElseThrow().getId()
                ));
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Белкнига")).findFirst().orElseThrow().getId(),
                books.stream().filter(x ->
                        x.getTitle().equals("Чайка")).findFirst().orElseThrow().getId()
        ));
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Белкнига")).findFirst().orElseThrow().getId(),
                books.stream().filter(x -> x.getTitle().equals("Капитанская дочка")).findFirst().orElseThrow().getId()
                ));
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Букинист")).findFirst().orElseThrow().getId(),
                books.stream().filter(x -> x.getTitle().equals("Анна Каренина")).findFirst().orElseThrow().getId()
                ));
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Букинист")).findFirst().orElseThrow().getId(),
                books.stream().filter(x ->
                        x.getTitle().equals("Идиот")).findFirst().orElseThrow().getId()
        ));
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Букинист")).findFirst().orElseThrow().getId(),
                books.stream().filter(x -> x.getTitle().equals("Евгений Онегин")).findFirst().orElseThrow().getId()
                ));
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Oz")).findFirst().orElseThrow().getId(),
                books.stream().filter(x -> x.getTitle().equals("Преступление и наказание")).findFirst().orElseThrow().getId()
                ));
        shopBooks.add(new ShopBook(
                shops.stream().filter(x ->
                        x.getName().equals("Oz")).findFirst().orElseThrow().getId(),
                books.stream().filter(x -> x.getTitle().equals("Вишнёвый сад")).findFirst().orElseThrow().getId()
                ));
        return shopBooks;
    }
}
