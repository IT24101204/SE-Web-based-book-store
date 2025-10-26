package org.example.bookretail.controller;

import org.example.bookretail.model.Book;
import org.example.bookretail.repository.BookRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CheckoutController {

    private final BookRepository bookRepository;

    public CheckoutController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @GetMapping("/checkout")
    public String checkout(@RequestParam Long bookId,
                           @RequestParam(required = false, defaultValue = "1") Integer quantity,
                           Model model) {
        Book book = bookRepository.findById(bookId).orElseThrow();
        model.addAttribute("book", book);
        model.addAttribute("quantity", quantity == null || quantity < 1 ? 1 : quantity);
        return "checkout";
    }
}





