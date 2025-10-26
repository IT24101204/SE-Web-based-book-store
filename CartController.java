package org.example.bookretail.controller;

import org.example.bookretail.model.Book;
import org.example.bookretail.model.CartItem;
import org.example.bookretail.repository.BookRepository;
import org.example.bookretail.repository.CartItemRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartItemRepository cartItemRepository;
    private final BookRepository bookRepository;

    public CartController(CartItemRepository cartItemRepository, BookRepository bookRepository) {
        this.cartItemRepository = cartItemRepository;
        this.bookRepository = bookRepository;
    }

    @GetMapping
    public String view(Model model, Authentication auth) {
        List<CartItem> items = cartItemRepository.findByUserEmail(auth.getName());
        double total = items.stream().map(CartItem::getPrice).mapToDouble(Double::doubleValue).sum();
        model.addAttribute("items", items);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/add")
    @Transactional
    public String add(@RequestParam Long bookId,
                      @RequestParam(defaultValue = "1") Integer quantity,
                      Authentication auth) {
        Book book = bookRepository.findById(bookId).orElseThrow();
        CartItem item = new CartItem();
        item.setBookId(book.getId());
        item.setBookTitle(book.getTitle());
        item.setPrice(book.getPrice() * (quantity == null || quantity < 1 ? 1 : quantity));
        item.setQuantity(quantity);
        item.setUserEmail(auth.getName());
        cartItemRepository.save(item);
        return "redirect:/cart";
    }

    @PostMapping("/{id}")
    @Transactional
    public String update(@PathVariable Long id,
                         @RequestParam Integer quantity) {
        CartItem item = cartItemRepository.findById(id).orElseThrow();
        int oldQty = item.getQuantity() == null ? 1 : Math.max(item.getQuantity(), 1);
        double unitPrice = item.getPrice() == null ? 0.0 : (item.getPrice() / oldQty);
        int newQty = quantity == null ? oldQty : Math.max(quantity, 1);
        item.setQuantity(newQty);
        // store line total in price
        item.setPrice(unitPrice * newQty);
        cartItemRepository.save(item);
        return "redirect:/cart";
    }

    @PostMapping("/{id}/delete")
    @Transactional
    public String delete(@PathVariable Long id) {
        cartItemRepository.deleteById(id);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    @Transactional
    public String clear(Authentication auth) {
        cartItemRepository.deleteByUserEmail(auth.getName());
        return "redirect:/cart";
    }
}


