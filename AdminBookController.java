package org.example.bookretail.controller;

import org.example.bookretail.model.Book;
import org.example.bookretail.repository.BookRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/books")
public class AdminBookController {

    private final BookRepository bookRepository;

    public AdminBookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public String list(Model model) {
        List<Book> books = bookRepository.findAll();
        model.addAttribute("books", books);
        model.addAttribute("book", new Book());
        return "admin-books";
    }

    @PostMapping
    public String create(@ModelAttribute Book book) {
        System.out.println("Creating new book:");
        System.out.println("ISBN: " + book.getIsbn());
        System.out.println("Description: " + book.getDescription());
        System.out.println("Image URL: " + book.getImageUrl());
        
        Book saved = bookRepository.save(book);
        System.out.println("Saved book ISBN: " + saved.getIsbn());
        System.out.println("Saved book Description: " + saved.getDescription());
        System.out.println("Saved book Image URL: " + saved.getImageUrl());
        
        return "redirect:/admin/books?created";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @ModelAttribute Book form) {
        Book b = bookRepository.findById(id).orElseThrow();
        System.out.println("Updating book ID: " + id);
        System.out.println("Form ISBN: " + form.getIsbn());
        System.out.println("Form Description: " + form.getDescription());
        System.out.println("Form Image URL: " + form.getImageUrl());
        
        b.setTitle(form.getTitle());
        b.setAuthor(form.getAuthor());
        b.setIsbn(form.getIsbn());
        b.setPrice(form.getPrice());
        b.setCategory(form.getCategory());
        b.setDescription(form.getDescription());
        b.setStock(form.getStock());
        b.setImageUrl(form.getImageUrl());
        
        Book saved = bookRepository.save(b);
        System.out.println("Saved book ISBN: " + saved.getIsbn());
        System.out.println("Saved book Description: " + saved.getDescription());
        System.out.println("Saved book Image URL: " + saved.getImageUrl());
        
        return "redirect:/admin/books?updated";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        bookRepository.deleteById(id);
        return "redirect:/admin/books?deleted";
    }
}


