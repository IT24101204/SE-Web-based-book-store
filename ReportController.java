package org.example.bookretail.controller;

import org.example.bookretail.model.Payment;
import org.example.bookretail.repository.PaymentRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/admin/reports")
public class ReportController {

    private final PaymentRepository paymentRepository;

    public ReportController(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    @GetMapping
    public String reports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            Model model) {
        List<Payment> payments = paymentRepository.findAll();
        // Simple in-memory date filtering
        if (from != null) {
            Date fromDate = Date.from(from.atStartOfDay(ZoneId.systemDefault()).toInstant());
            payments = payments.stream().filter(p -> p.getCreatedAt().isAfter(fromDate.toInstant())).toList();
        }
        if (to != null) {
            Date toDate = Date.from(to.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            payments = payments.stream().filter(p -> p.getCreatedAt().isBefore(toDate.toInstant())).toList();
        }
        double total = payments.stream().map(Payment::getAmount).filter(a -> a != null).mapToDouble(Double::doubleValue).sum();
        model.addAttribute("payments", payments);
        model.addAttribute("total", total);
        return "admin-reports";
    }

    @GetMapping(path = "/pdf")
    public void exportPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            HttpServletResponse response) throws Exception {
        List<Payment> payments = paymentRepository.findAll();
        if (from != null) {
            Date fromDate = Date.from(from.atStartOfDay(ZoneId.systemDefault()).toInstant());
            payments = payments.stream().filter(p -> p.getCreatedAt().isAfter(fromDate.toInstant())).toList();
        }
        if (to != null) {
            Date toDate = Date.from(to.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());
            payments = payments.stream().filter(p -> p.getCreatedAt().isBefore(toDate.toInstant())).toList();
        }
        double total = payments.stream().map(Payment::getAmount).filter(a -> a != null).mapToDouble(Double::doubleValue).sum();

        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", "attachment; filename=payments-report.pdf");

        Document doc = new Document(PageSize.A4);
        PdfWriter.getInstance(doc, response.getOutputStream());
        doc.open();
        Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        Paragraph title = new Paragraph("Lanka Book - Payments Report", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);
        doc.add(new Paragraph("\n"));
        doc.add(new Paragraph("Total: $" + String.format("%.2f", total)));
        doc.add(new Paragraph("Filters: from=" + (from != null ? from : "-") + ", to=" + (to != null ? to : "-") ));
        doc.add(new Paragraph("\n"));

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.addCell("ID");
        table.addCell("Order");
        table.addCell("User");
        table.addCell("Amount");
        table.addCell("Method");
        table.addCell("Status");
        for (Payment p : payments) {
            table.addCell(String.valueOf(p.getId()));
            table.addCell(String.valueOf(p.getOrderId()));
            table.addCell(p.getUserEmail());
            table.addCell(String.format("%.2f", p.getAmount()));
            table.addCell(p.getMethod());
            table.addCell(p.getStatus());
        }
        doc.add(table);
        doc.close();
    }
}


