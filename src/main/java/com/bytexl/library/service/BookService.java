package com.bytexl.library.service;

import com.bytexl.library.entity.Book;

import java.util.List;

public interface BookService {

    List<Book> getAllBooks();

    List<Book> searchBooks(String keyword);

    Book getBookById(Long id);

    Book createBook(Book book);

    Book updateBook(Long id, Book updatedBook);

    void deleteBook(Long id);

    long countTotalTitles();

    long countTotalCopies();

    long countAvailableCopies();
}
