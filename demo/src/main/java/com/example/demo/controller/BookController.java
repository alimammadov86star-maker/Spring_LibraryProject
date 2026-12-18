package com.example.demo.controller;

import com.example.demo.model.dto.book.BookRequest;
import com.example.demo.model.dto.book.BookResponse;
import com.example.demo.model.entity.Book;
import com.example.demo.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/books")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "BookAPI Controller", description = "End-Points for Books")
public class BookController {

    private final BookService bookService;

    @Operation(
            summary = "Get All Books",
            description = "Returns all books from Database"
    )
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping
    public List<BookResponse> getAllBooks() {
        return bookService.getAll();
    }

    @GetMapping("/paginated")
    public Page<BookResponse> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return bookService.getAllPaginated(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @Operation(
            summary = "Create book",
            description = "Creates book in Database"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created!"),
            @ApiResponse(responseCode = "400", description = "Invalid request data!"),
            @ApiResponse(responseCode = "401", description = "Authentication required!"),
            @ApiResponse(responseCode = "403", description = "ADMIN access required!")
    })
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public BookResponse createBook(@Valid @RequestBody BookRequest bookRequest) {
        return bookService.create(bookRequest);
    }

    @Operation(
            summary = "Update book",
            description = "Updates book in Database"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book updated!"),
            @ApiResponse(responseCode = "400", description = "Invalid request data!"),
            @ApiResponse(responseCode = "401", description = "Authentication required!"),
            @ApiResponse(responseCode = "403", description = "ADMIN access required!")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public BookResponse updateBook(@PathVariable Long id, @Valid @RequestBody BookRequest bookRequest) {
        return bookService.update(id, bookRequest);
    }

    @Operation(
            summary = "Delete book",
            description = "Deletes book in Database"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book deleted!"),
            @ApiResponse(responseCode = "400", description = "Invalid request data!"),
            @ApiResponse(responseCode = "401", description = "Authentication required!"),
            @ApiResponse(responseCode = "403", description = "ADMIN access required!")
    })
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    public void deleteBook(@PathVariable Long id) {
        bookService.delete(id);
    }

    // Query Methods
    @GetMapping("/search/title")
    public List<Book> getBooksByTitle(@RequestParam String title) {
        return bookService.getByTitle(title);
    }

    @GetMapping("/search/genre")
    public List<Book> getBooksByGenre(@RequestParam String genre) {
        return bookService.getByGenre(genre);
    }

    @GetMapping("/price/greater")
    public List<Book> getBooksByMinPrice(@RequestParam Double price) {
        return bookService.getByMinPrice(price);
    }

    @GetMapping("/price/less")
    public List<Book> getBooksByMaxPrice(@RequestParam Double price) {
        return bookService.getByMaxPrice(price);
    }
}
