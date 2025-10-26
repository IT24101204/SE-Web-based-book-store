package org.example.bookretail.controller;

import org.example.bookretail.model.Book;
import org.example.bookretail.model.Order;
import org.example.bookretail.repository.BookRepository;
import org.example.bookretail.model.Payment;
import org.example.bookretail.repository.PaymentRepository;
import org.example.bookretail.repository.OrderRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class OrderController {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final PaymentRepository paymentRepository;

    public OrderController(OrderRepository orderRepository, BookRepository bookRepository, PaymentRepository paymentRepository) {
        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/orders/my")
    public String myOrders(Authentication auth, Model model) {
        List<Order> orders = orderRepository.findByUserEmailOrderByCreatedAtDesc(auth.getName());
        model.addAttribute("orders", orders);
        return "orders-my";
    }

    @PostMapping("/orders/buy")
    public String buyNow(@RequestParam Long bookId,
                         @RequestParam Integer quantity,
                         Authentication auth) {
        Book book = bookRepository.findById(bookId).orElseThrow();
        Order order = new Order();
        order.setBookId(book.getId());
        order.setBookTitle(book.getTitle());
        order.setPrice(book.getPrice());
        order.setQuantity(quantity == null || quantity <= 0 ? 1 : quantity);
        order.setUserEmail(auth.getName());
        order.setStatus("PLACED");
        Order saved = orderRepository.save(order);

        Payment payment = new Payment();
        payment.setOrderId(saved.getId());
        payment.setUserEmail(auth.getName());
        payment.setAmount(book.getPrice() * order.getQuantity());
        payment.setMethod("CARD");
        payment.setCardLast4("4242");
        payment.setStatus("SUCCESS");
        paymentRepository.save(payment);

        return "redirect:/orders/my?placed&paid";
    }
}


