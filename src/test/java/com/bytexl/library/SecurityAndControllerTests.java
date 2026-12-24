package com.bytexl.library;

import com.bytexl.library.config.CustomLoginSuccessHandler;
import com.bytexl.library.config.SecurityConfig;
import com.bytexl.library.controller.AdminController;
import com.bytexl.library.controller.AuthController;
import com.bytexl.library.controller.StudentController;
import com.bytexl.library.entity.Book;
import com.bytexl.library.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = {AuthController.class, AdminController.class, StudentController.class})
@Import({SecurityConfig.class, CustomLoginSuccessHandler.class})
class SecurityAndControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Test
    void unauthenticatedUserRedirectedToLogin() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mockMvc.perform(get("/student/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void loginPageIsAccessible() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void studentCanAccessStudentDashboardAndSearch() throws Exception {
        when(bookService.searchBooks("Clean")).thenReturn(List.of());
        when(bookService.countTotalTitles()).thenReturn(0L);
        when(bookService.countAvailableCopies()).thenReturn(0L);

        mockMvc.perform(get("/student/dashboard").param("keyword", "Clean"))
                .andExpect(status().isOk())
                .andExpect(view().name("student-dashboard"));
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void studentBlockedFromAdminDirectUrls() throws Exception {
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));

        mockMvc.perform(get("/admin/books/new"))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));

        mockMvc.perform(post("/admin/books/delete/1").with(csrf()))
                .andExpect(status().isForbidden())
                .andExpect(forwardedUrl("/access-denied"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminCanAccessDashboardAndAddValidBook() throws Exception {
        when(bookService.searchBooks("")).thenReturn(List.of());
        when(bookService.countTotalTitles()).thenReturn(0L);
        when(bookService.countTotalCopies()).thenReturn(0L);
        when(bookService.countAvailableCopies()).thenReturn(0L);
        when(bookService.createBook(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin-dashboard"));

        mockMvc.perform(post("/admin/books")
                        .with(csrf())
                        .param("title", "Effective Java")
                        .param("author", "Joshua Bloch")
                        .param("isbn", "978-0134685991")
                        .param("category", "Java & Spring")
                        .param("publishedYear", "2018")
                        .param("quantity", "5")
                        .param("availableQuantity", "4")
                        .param("description", "Best practices for Java"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void invalidBookReturnsFormWithValidationErrors() throws Exception {
        mockMvc.perform(post("/admin/books")
                        .with(csrf())
                        .param("title", "")
                        .param("author", "")
                        .param("isbn", "12")
                        .param("category", "")
                        .param("publishedYear", "900")
                        .param("quantity", "2")
                        .param("availableQuantity", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().attributeHasFieldErrors("book",
                        "title", "author", "isbn", "category", "publishedYear", "availableQuantity"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void logoutRedirectsToLoginWithFlag() throws Exception {
        mockMvc.perform(post("/logout").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout=true"));
    }
}
