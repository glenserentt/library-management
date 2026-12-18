package com.example.library.controller;

import com.example.library.dto.BookDTO;
import com.example.library.dto.CreateBookDTO;
import com.example.library.entity.*;
import com.example.library.repository.*;
import com.example.library.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;

    public BookController(BookService bookService, AuthorRepository authorRepository, CategoryRepository categoryRepository) {
        this.bookService = bookService;
        this.authorRepository = authorRepository;
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public ResponseEntity<List<BookDTO>> getAllBooks() {
        return ResponseEntity.ok(bookService.findAll().stream().map(this::toDTO).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookDTO> getBookById(@PathVariable Long id) {
        return bookService.findById(id).map(b -> ResponseEntity.ok(toDTO(b)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BookDTO> createBook(@Valid @RequestBody CreateBookDTO dto) {
        Author author = authorRepository.findById(dto.getAuthorId()).orElse(null);
        Category category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        if (author == null || category == null) return ResponseEntity.badRequest().build();

        Book book = new Book(dto.getTitle(), dto.getIsbn(), dto.getPublicationDate(), dto.getAvailableCopies());
        book.setAuthor(author);
        book.setCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(bookService.save(book)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BookDTO> updateBook(@PathVariable Long id, @Valid @RequestBody CreateBookDTO dto) {
        if (bookService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        Author author = authorRepository.findById(dto.getAuthorId()).orElse(null);
        Category category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        if (author == null || category == null) return ResponseEntity.badRequest().build();

        Book book = new Book(dto.getTitle(), dto.getIsbn(), dto.getPublicationDate(), dto.getAvailableCopies());
        book.setId(id);
        book.setAuthor(author);
        book.setCategory(category);
        return ResponseEntity.ok(toDTO(bookService.save(book)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (bookService.findById(id).isEmpty()) return ResponseEntity.notFound().build();
        bookService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookDTO>> searchBooks(@RequestParam String title) {
        return ResponseEntity.ok(bookService.findByTitleContaining(title).stream().map(this::toDTO).toList());
    }

    private BookDTO toDTO(Book b) {
        BookDTO dto = new BookDTO();
        dto.setId(b.getId());
        dto.setTitle(b.getTitle());
        dto.setIsbn(b.getIsbn());
        dto.setPublicationDate(b.getPublicationDate());
        dto.setAvailableCopies(b.getAvailableCopies());
        if (b.getAuthor() != null) {
            dto.setAuthorId(b.getAuthor().getId());
            dto.setAuthorName(b.getAuthor().getFirstName() + " " + b.getAuthor().getLastName());
        }
        if (b.getCategory() != null) {
            dto.setCategoryId(b.getCategory().getId());
            dto.setCategoryName(b.getCategory().getName());
        }
        return dto;
    }
}