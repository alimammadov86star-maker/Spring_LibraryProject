package com.example.demo.controller;

import com.example.demo.model.dto.author.AuthorRequest;
import com.example.demo.model.dto.author.AuthorResponse;
import com.example.demo.model.entity.Author;
import com.example.demo.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/authors")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "AuthorApiController", description = "End-Points for authors")
public class AuthorController {

    private final AuthorService authorService;
    @Operation(summary = "Get all authors", description = "Return all authors from a database")

    @GetMapping
    public List<AuthorResponse> getAllAuthors() {
        return authorService.getAll();
    }

    @Operation(summary = "Get all authors paginated", description = "Return all authors from a database paginated")

    @GetMapping("/paginated")
    public Page<AuthorResponse> getAllPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        return authorService.getAllPaginated(page, size);
    }

    @Operation(summary = "Get all authors by id", description = "Returns all authors by id from a database paginated")

    @GetMapping("/{id}")
    @Parameter(description = "Unique author ID", example = "1")
    public Author getAuthorById(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book created sucsessfuly"),
            @ApiResponse(responseCode = "400", description = "Invalid request data"),
            @ApiResponse(responseCode = "401", description = "Authentification required"),
            @ApiResponse(responseCode = "403", description = "Admin acsses required")
    })
    @PostMapping
    public AuthorResponse creatAuthor(@Valid @RequestBody AuthorRequest authorRequest) {
        return authorService.create(authorRequest);
    }

    @PutMapping("/update/{id}")
    public Author updateAuthor(@PathVariable Long id, @RequestBody Author author) {
        return authorService.update(id,author);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteAuthor(@PathVariable Long id) {
        authorService.delete(id);
    }

}