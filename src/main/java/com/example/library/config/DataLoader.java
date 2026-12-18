package com.example.library.config;

import com.example.library.entity.*;
import com.example.library.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(AuthorRepository authorRepository, CategoryRepository categoryRepository,
                      BookRepository bookRepository, UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            Category fiction = categoryRepository.save(new Category("Художественная литература", "Романы"));
            categoryRepository.save(new Category("Научная литература", "Учебники"));

            Author tolstoy = new Author("Лев", "Толстой");
            tolstoy.setBirthDate(LocalDate.of(1828, 9, 9));
            authorRepository.save(tolstoy);

            Book warAndPeace = new Book("Война и мир", "978-5-17-123456-7", LocalDate.of(1869, 1, 1), 5);
            warAndPeace.setAuthor(tolstoy);
            warAndPeace.setCategory(fiction);
            bookRepository.save(warAndPeace);
        }

        if (!userRepository.existsByEmail("admin@library.com")) {
            User admin = new User();
            admin.setEmail("admin@library.com");
            admin.setPassword(passwordEncoder.encode("password123"));
            admin.setFirstName("Администратор");
            admin.setLastName("Системы");
            admin.setCreatedAt(LocalDateTime.now());
            userRepository.save(admin);
        }
    }
}