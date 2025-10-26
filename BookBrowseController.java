package org.example.bookretail.controller;

import org.example.bookretail.model.Book;
import org.example.bookretail.repository.BookRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.MediaType;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/books")
public class BookBrowseController {

    private final BookRepository bookRepository;

    public BookBrowseController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public String search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "title") String sort,
            @RequestParam(required = false, defaultValue = "asc") String dir,
            Model model) {
        
        // If search parameter is provided, use it for title, author, and description search
        if (search != null && !search.trim().isEmpty()) {
            title = search;
            author = search;
        }
        
        List<Book> books = bookRepository.search(title, author, category, minPrice, maxPrice);
        
        // If search parameter is provided, filter by description as well
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase();
            books = new ArrayList<>(books.stream()
                .filter(book -> 
                    (book.getDescription() != null && book.getDescription().toLowerCase().contains(searchLower)) ||
                    (book.getTitle() != null && book.getTitle().toLowerCase().contains(searchLower)) ||
                    (book.getAuthor() != null && book.getAuthor().toLowerCase().contains(searchLower))
                )
                .toList());
        }
        
        books.sort((a,b) -> {
            int cmp = 0;
            switch (sort) {
                case "author" -> cmp = safe(a.getAuthor()).compareToIgnoreCase(safe(b.getAuthor()));
                case "price" -> cmp = safe(a.getPrice()).compareTo(safe(b.getPrice()));
                case "category" -> cmp = safe(a.getCategory()).compareToIgnoreCase(safe(b.getCategory()));
                default -> cmp = safe(a.getTitle()).compareToIgnoreCase(safe(b.getTitle()));
            }
            return "desc".equalsIgnoreCase(dir) ? -cmp : cmp;
        });
        model.addAttribute("books", books);
        return "books";
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    public List<Book> searchAjax(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false, defaultValue = "title") String sort,
            @RequestParam(required = false, defaultValue = "asc") String dir) {
        
        // If search parameter is provided, use it for title, author, and description search
        if (search != null && !search.trim().isEmpty()) {
            title = search;
            author = search;
        }
        
        List<Book> books = bookRepository.search(title, author, category, minPrice, maxPrice);
        
        // If search parameter is provided, filter by description as well
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase();
            books = new ArrayList<>(books.stream()
                .filter(book -> 
                    (book.getDescription() != null && book.getDescription().toLowerCase().contains(searchLower)) ||
                    (book.getTitle() != null && book.getTitle().toLowerCase().contains(searchLower)) ||
                    (book.getAuthor() != null && book.getAuthor().toLowerCase().contains(searchLower))
                )
                .toList());
        }
        
        books.sort((a,b) -> {
            int cmp = 0;
            switch (sort) {
                case "author" -> cmp = safe(a.getAuthor()).compareToIgnoreCase(safe(b.getAuthor()));
                case "price" -> cmp = safe(a.getPrice()).compareTo(safe(b.getPrice()));
                case "category" -> cmp = safe(a.getCategory()).compareToIgnoreCase(safe(b.getCategory()));
                default -> cmp = safe(a.getTitle()).compareToIgnoreCase(safe(b.getTitle()));
            }
            return "desc".equalsIgnoreCase(dir) ? -cmp : cmp;
        });
        
        return books;
    }

    private String safe(String v) { return v == null ? "" : v; }
    private Double safe(Double v) { return v == null ? 0.0 : v; }
}


