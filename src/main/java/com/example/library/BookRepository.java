package com.example.library;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BookRepository {
    private final List<Book> books = Collections.synchronizedList(new ArrayList<>());

    public BookRepository() {
        seed();
    }

    public void add(Book book) {
        books.remove(book);
        books.add(book);
    }

    public boolean remove(int id) {
        return books.removeIf(b -> b.getId() == id);
    }

    public boolean update(Book updated) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getId() == updated.getId()) {
                books.set(i, updated);
                return true;
            }
        }
        return false;
    }

    public List<Book> findAll() {
        return new ArrayList<>(books);
    }

    public Optional<Book> findById(int id) {
        return books.stream().filter(b -> b.getId() == id).findFirst();
    }

    public List<Book> findTitleContainsProgramming() {
        String keyword = TextUtils.normalize("lap trinh");
        return books.stream()
                .filter(b -> TextUtils.normalize(b.getTitle()).contains(keyword))
                .collect(Collectors.toList());
    }

    public List<Book> findCheaperOrEqual(int limit, double price) {
        return books.stream()
                .filter(b -> b.getPrice() <= price)
                .sorted(Comparator.comparingDouble(Book::getPrice))
                .limit(limit)
                .collect(Collectors.toList());
    }

    public List<Book> findByAuthors(List<String> authors) {
        List<String> normalized = authors.stream()
                .map(TextUtils::normalize)
                .collect(Collectors.toList());

        return books.stream()
                .filter(b -> normalized.contains(TextUtils.normalize(b.getAuthor())))
                .collect(Collectors.toList());
    }

    private void seed() {
        books.add(new Book(1, "Lập trình Java", "Nguyen Van A", 120.0));
        books.add(new Book(2, "Cấu trúc dữ liệu", "Tran Thi B", 95.5));
        books.add(new Book(3, "Lập trình Web", "Le Van C", 110.0));
        books.add(new Book(4, "Thuật toán", "Nguyen Van A", 130.0));
    }
}
