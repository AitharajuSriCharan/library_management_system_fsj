package com.bytexl.library.service;

import com.bytexl.library.entity.Book;
import com.bytexl.library.exception.DuplicateResourceException;
import com.bytexl.library.exception.ResourceNotFoundException;
import com.bytexl.library.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    public BookServiceImpl(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public List<Book> getAllBooks() {
        return bookRepository.findAllByOrderByIdDesc();
    }

    @Override
    public List<Book> searchBooks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookRepository.searchBooks(keyword.trim());
    }

    @Override
    public Book getBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));
    }

    @Override
    @Transactional
    public Book createBook(Book book) {
        normalizeBook(book);
        validateQuantities(book);

        if (bookRepository.existsByIsbn(book.getIsbn())) {
            throw new DuplicateResourceException("A book with ISBN '" + book.getIsbn() + "' already exists.");
        }

        return bookRepository.save(book);
    }

    @Override
    @Transactional
    public Book updateBook(Long id, Book updatedBook) {
        Book existingBook = getBookById(id);
        normalizeBook(updatedBook);
        validateQuantities(updatedBook);

        bookRepository.findByIsbn(updatedBook.getIsbn())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new DuplicateResourceException("Another book with ISBN '" + updatedBook.getIsbn() + "' already exists.");
                });

        existingBook.setTitle(updatedBook.getTitle());
        existingBook.setAuthor(updatedBook.getAuthor());
        existingBook.setIsbn(updatedBook.getIsbn());
        existingBook.setCategory(updatedBook.getCategory());
        existingBook.setPublishedYear(updatedBook.getPublishedYear());
        existingBook.setQuantity(updatedBook.getQuantity());
        existingBook.setAvailableQuantity(updatedBook.getAvailableQuantity());
        existingBook.setDescription(updatedBook.getDescription());

        return bookRepository.save(existingBook);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book existingBook = getBookById(id);
        bookRepository.delete(existingBook);
    }

    @Override
    public long countTotalTitles() {
        return bookRepository.count();
    }

    @Override
    public long countTotalCopies() {
        return bookRepository.findAll().stream()
                .mapToLong(book -> book.getQuantity() != null ? book.getQuantity() : 0)
                .sum();
    }

    @Override
    public long countAvailableCopies() {
        return bookRepository.findAll().stream()
                .mapToLong(book -> book.getAvailableQuantity() != null ? book.getAvailableQuantity() : 0)
                .sum();
    }

    private void normalizeBook(Book book) {
        if (book.getTitle() != null) {
            book.setTitle(book.getTitle().trim());
        }
        if (book.getAuthor() != null) {
            book.setAuthor(book.getAuthor().trim());
        }
        if (book.getIsbn() != null) {
            book.setIsbn(book.getIsbn().trim());
        }
        if (book.getCategory() != null) {
            book.setCategory(book.getCategory().trim());
        }
        if (book.getDescription() != null) {
            book.setDescription(book.getDescription().trim());
        }
    }

    private void validateQuantities(Book book) {
        if (book.getQuantity() != null && book.getAvailableQuantity() != null
                && book.getAvailableQuantity() > book.getQuantity()) {
            throw new IllegalArgumentException("Available copies cannot exceed total quantity.");
        }
    }
}
