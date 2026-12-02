package com.carRental.demo.controller;

import com.carRental.demo.entity.Booking;
import com.carRental.demo.entity.Payment;
import com.carRental.demo.service.BookingService;
import com.carRental.demo.service.PaymentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin/bookings")
public class AdminBookingController {

    private final BookingService bookingService;
    private final PaymentService paymentService;

    public AdminBookingController(BookingService bookingService, PaymentService paymentService){
        this.bookingService = bookingService;
        this.paymentService = paymentService;
    }

    @GetMapping
    public String listBookings(Model model) {
        List<Booking> bookings = bookingService.getAllBookings();

        Map<Long, BigDecimal> paidTotals = new HashMap<>();
        for (Booking booking : bookings) {
            paidTotals.put(booking.getBookingId(), paymentService.getTotalPaid(booking.getBookingId()));
        }

        model.addAttribute("bookings", bookings);
        model.addAttribute("paidTotals", paidTotals);
        return "admin-bookings";
    }

    @PostMapping("/{id}/confirm")
    public String confirmBooking(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.confirmBooking(id);
            redirectAttributes.addFlashAttribute("message", "Booking confirmed.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bookings";
    }

    @PostMapping("/{id}/payments")
    public String recordPayment(@PathVariable Long id,
                                @RequestParam BigDecimal amount,
                                @RequestParam String method,
                                RedirectAttributes redirectAttributes) {
        try {
            Payment payment = new Payment();
            payment.setAmount(amount);
            payment.setMethod(method);

            paymentService.addPayment(id, payment);
            redirectAttributes.addFlashAttribute("message", "Payment recorded.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bookings";
    }
}
