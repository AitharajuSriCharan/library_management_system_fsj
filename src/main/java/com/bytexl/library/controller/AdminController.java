package com.bytexl.library.controller;

import com.bytexl.library.entity.Book;
import com.bytexl.library.exception.DuplicateResourceException;
import com.bytexl.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final BookService bookService;

    public AdminController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(value = "keyword", required = false) String keyword,
                            Model model) {
        String searchKeyword = keyword != null ? keyword.trim() : "";
        model.addAttribute("books", bookService.searchBooks(searchKeyword));
        model.addAttribute("keyword", searchKeyword);
        model.addAttribute("totalTitles", bookService.countTotalTitles());
        model.addAttribute("totalCopies", bookService.countTotalCopies());
        model.addAttribute("availableCopies", bookService.countAvailableCopies());
        return "admin-dashboard";
    }

    @GetMapping("/books/new")
    public String showAddBookForm(Model model) {
        Book book = new Book();
        book.setQuantity(1);
        book.setAvailableQuantity(1);
        model.addAttribute("book", book);
        model.addAttribute("isEdit", false);
        return "book-form";
    }

    @PostMapping("/books")
    public String createBook(@Valid @ModelAttribute("book") Book book,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        validateAvailableQuantity(book, bindingResult);

        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "book-form";
        }

        try {
            bookService.createBook(book);
        } catch (DuplicateResourceException ex) {
            bindingResult.rejectValue("isbn", "duplicate.isbn", ex.getMessage());
            model.addAttribute("isEdit", false);
            return "book-form";
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("availableQuantity", "invalid.quantity", ex.getMessage());
            model.addAttribute("isEdit", false);
            return "book-form";
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Book \"" + book.getTitle() + "\" was added successfully.");
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/books/edit/{id}")
    public String showEditBookForm(@PathVariable("id") Long id, Model model) {
        Book book = bookService.getBookById(id);
        model.addAttribute("book", book);
        model.addAttribute("isEdit", true);
        return "book-form";
    }

    @PostMapping("/books/update/{id}")
    public String updateBook(@PathVariable("id") Long id,
                             @Valid @ModelAttribute("book") Book book,
                             BindingResult bindingResult,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        validateAvailableQuantity(book, bindingResult);

        if (bindingResult.hasErrors()) {
            book.setId(id);
            model.addAttribute("isEdit", true);
            return "book-form";
        }

        try {
            bookService.updateBook(id, book);
        } catch (DuplicateResourceException ex) {
            book.setId(id);
            bindingResult.rejectValue("isbn", "duplicate.isbn", ex.getMessage());
            model.addAttribute("isEdit", true);
            return "book-form";
        } catch (IllegalArgumentException ex) {
            book.setId(id);
            bindingResult.rejectValue("availableQuantity", "invalid.quantity", ex.getMessage());
            model.addAttribute("isEdit", true);
            return "book-form";
        }

        redirectAttributes.addFlashAttribute("successMessage",
                "Book \"" + book.getTitle() + "\" was updated successfully.");
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/books/delete/{id}")
    public String deleteBook(@PathVariable("id") Long id,
                             RedirectAttributes redirectAttributes) {
        Book book = bookService.getBookById(id);
        bookService.deleteBook(id);
        redirectAttributes.addFlashAttribute("successMessage",
                "Book \"" + book.getTitle() + "\" was deleted successfully.");
        return "redirect:/admin/dashboard";
    }

    private void validateAvailableQuantity(Book book, BindingResult bindingResult) {
        if (book.getQuantity() != null && book.getAvailableQuantity() != null
                && book.getAvailableQuantity() > book.getQuantity()) {
            bindingResult.rejectValue(
                    "availableQuantity",
                    "available.exceeds.total",
                    "Available copies cannot exceed total quantity."
            );
        }
    }
}
