package org.example.bookretail.controller;

import org.example.bookretail.model.Book;
import org.example.bookretail.model.Order;
import org.example.bookretail.model.Payment;
import org.example.bookretail.repository.BookRepository;
import org.example.bookretail.repository.OrderRepository;
import org.example.bookretail.repository.PaymentRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PaymentController {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public PaymentController(BookRepository bookRepository, OrderRepository orderRepository, PaymentRepository paymentRepository) {
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/payment")
    public String payment(@RequestParam Long bookId,
                          @RequestParam Integer quantity,
                          Model model) {
        Book book = bookRepository.findById(bookId).orElseThrow();
        int qty = quantity == null || quantity < 1 ? 1 : quantity;
        model.addAttribute("book", book);
        model.addAttribute("quantity", qty);
        model.addAttribute("amount", (book.getPrice() == null ? 0.0 : book.getPrice()) * qty);
        return "payment";
    }

    @PostMapping("/payment")
    public String pay(@RequestParam Long bookId,
                      @RequestParam Integer quantity,
                      @RequestParam String name,
                      @RequestParam String cardNumber,
                      @RequestParam String expiry,
                      @RequestParam String cvc,
                      Authentication auth) {
        Book book = bookRepository.findById(bookId).orElseThrow();
        int qty = quantity == null || quantity < 1 ? 1 : quantity;

        Order order = new Order();
        order.setBookId(book.getId());
        order.setBookTitle(book.getTitle());
        order.setPrice(book.getPrice());
        order.setQuantity(qty);
        order.setUserEmail(auth.getName());
        order.setStatus("PLACED");
        Order saved = orderRepository.save(order);

        Payment p = new Payment();
        p.setOrderId(saved.getId());
        p.setUserEmail(auth.getName());
        p.setAmount((book.getPrice() == null ? 0.0 : book.getPrice()) * qty);
        p.setMethod("CARD");
        String last4 = cardNumber != null && cardNumber.length() >= 4 ? cardNumber.substring(cardNumber.length() - 4) : "0000";
        p.setCardLast4(last4);
        p.setStatus("SUCCESS");
        paymentRepository.save(p);

        return "redirect:/orders/my?paid";
    }
}





