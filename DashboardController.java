package org.example.bookretail.controller;

import org.example.bookretail.repository.BookRepository;
import org.example.bookretail.repository.OrderRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.example.bookretail.model.Order;
import org.example.bookretail.repository.PaymentRepository;
import org.example.bookretail.repository.UserRepository;
import java.util.List;
import java.util.Objects;

@Controller
public class DashboardController {

    private final BookRepository bookRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    public DashboardController(BookRepository bookRepository, OrderRepository orderRepository,
                               PaymentRepository paymentRepository, UserRepository userRepository) {
        this.bookRepository = bookRepository;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/dashboard/user")
    public String userDashboard(Authentication auth, Model model) {
        model.addAttribute("books", bookRepository.findAll());
        model.addAttribute("greeting", "Welcome back, " + (auth != null ? auth.getName() : "Customer") + "!");
        model.addAttribute("ordersCount", auth != null ? orderRepository.findByUserEmailOrderByCreatedAtDesc(auth.getName()).size() : 0);
        return "dash-user";
    }

    @GetMapping("/dashboard/staff")
    public String staffDashboard(Model model) {
        model.addAttribute("totalBooks", bookRepository.count());
        List<Order> recent = orderRepository.findAll();
        model.addAttribute("recentOrders", recent);
        double recentRevenue = recent.stream()
                .map(Order::getPrice)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();
        model.addAttribute("recentRevenue", recentRevenue);
        return "dash-staff";
    }

    @GetMapping("/dashboard/admin")
    public String adminDashboard(Model model) {
        long totalBooks = bookRepository.count();
        long totalOrders = orderRepository.count();
        long totalUsers = userRepository.count();
        double totalRevenue = orderRepository.findAll().stream()
                .map(Order::getPrice)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();

        model.addAttribute("totalBooks", totalBooks);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalRevenue", totalRevenue);
        return "dash-admin";
    }
}


