package com.bytexl.library.controller;

import com.bytexl.library.service.BookService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {

    private final BookService bookService;

    public StudentController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(value = "keyword", required = false) String keyword,
                            Model model) {
        String searchKeyword = keyword != null ? keyword.trim() : "";
        model.addAttribute("books", bookService.searchBooks(searchKeyword));
        model.addAttribute("keyword", searchKeyword);
        model.addAttribute("totalTitles", bookService.countTotalTitles());
        model.addAttribute("availableCopies", bookService.countAvailableCopies());
        return "student-dashboard";
    }
}
