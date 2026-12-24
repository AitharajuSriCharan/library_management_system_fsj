package com.bytexl.library.config;

import com.bytexl.library.entity.Book;
import com.bytexl.library.entity.Role;
import com.bytexl.library.entity.User;
import com.bytexl.library.repository.BookRepository;
import com.bytexl.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           BookRepository bookRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User(
                    "admin",
                    passwordEncoder.encode("admin123"),
                    "Library Administrator",
                    "admin@bytexl.edu",
                    Role.ADMIN
            );
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("student")) {
            User student = new User(
                    "student",
                    passwordEncoder.encode("student123"),
                    "Demo Student",
                    "student@bytexl.edu",
                    Role.STUDENT
            );
            userRepository.save(student);
        }

        if (bookRepository.count() == 0) {
            List<Book> sampleBooks = List.of(
                    new Book(
                            "Clean Code",
                            "Robert C. Martin",
                            "978-0132350884",
                            "Software Engineering",
                            2008,
                            5,
                            4,
                            "A handbook of agile software craftsmanship covering readable, maintainable code."
                    ),
                    new Book(
                            "Spring in Action",
                            "Craig Walls",
                            "978-1617297571",
                            "Java & Spring",
                            2022,
                            6,
                            6,
                            "Comprehensive guide to building modern web applications with Spring Boot and Spring Security."
                    ),
                    new Book(
                            "Introduction to Algorithms",
                            "Thomas H. Cormen",
                            "978-0262046305",
                            "Computer Science",
                            2022,
                            4,
                            2,
                            "Foundational reference covering data structures, sorting, graphs, and algorithm analysis."
                    ),
                    new Book(
                            "Database System Concepts",
                            "Abraham Silberschatz",
                            "978-0078022159",
                            "Databases",
                            2019,
                            3,
                            0,
                            "Core principles of relational databases, SQL, normalization, and transaction management."
                    )
            );
            bookRepository.saveAll(sampleBooks);
        }
    }
}
