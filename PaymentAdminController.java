package org.example.bookretail.controller;

import org.example.bookretail.model.Payment;
import org.example.bookretail.repository.PaymentRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/payments")
public class PaymentAdminController {

    private final PaymentRepository paymentRepository;

    public PaymentAdminController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/{id}/bill")
    public String bill(@PathVariable Long id, Model model) {
        Payment p = paymentRepository.findById(id).orElseThrow();
        model.addAttribute("payment", p);
        return "payment-bill";
    }

    @GetMapping
    public String list(Model model) {
        List<Payment> payments = paymentRepository.findAll();
        model.addAttribute("payments", payments);
        return "admin-payments";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @RequestParam(required = false) String method,
                         @RequestParam(required = false) String cardLast4,
                         @RequestParam(required = false) String status) {
        Payment p = paymentRepository.findById(id).orElseThrow();
        if (method != null) p.setMethod(method);
        if (cardLast4 != null) p.setCardLast4(cardLast4);
        if (status != null) p.setStatus(status);
        paymentRepository.save(p);
        return "redirect:/admin/payments?updated";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        paymentRepository.deleteById(id);
        return "redirect:/admin/payments?deleted";
    }
}


