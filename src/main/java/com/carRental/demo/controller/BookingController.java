package com.carRental.demo.controller;

import com.carRental.demo.entity.Booking;
import com.carRental.demo.entity.Customer;
import com.carRental.demo.service.BookingService;
import com.carRental.demo.service.CustomerService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final CustomerService customerService;

    public BookingController(BookingService bookingService, CustomerService customerService){
        this.bookingService = bookingService;
        this.customerService = customerService;
    }

    @GetMapping
    public String myBookings(Principal principal, Model model) {
        Customer customer = customerService.getCustomerByEmail(principal.getName());
        model.addAttribute("bookings", bookingService.getBookingsByCustomer(customer.getCustomerId()));
        return "my-bookings";
    }

    @PostMapping
    public String createBooking(@RequestParam Long carId,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                @RequestParam Long pickupBranchId,
                                @RequestParam Long returnBranchId,
                                Principal principal,
                                RedirectAttributes redirectAttributes) {
        try {
            Customer customer = customerService.getCustomerByEmail(principal.getName());

            Booking booking = new Booking();
            booking.setStartDate(startDate);
            booking.setEndDate(endDate);

            bookingService.createBooking(booking, carId, customer.getCustomerId(), pickupBranchId, returnBranchId);

            redirectAttributes.addFlashAttribute("message", "Your booking has been created.");
            return "redirect:/bookings";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cars/" + carId;
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelBooking(@PathVariable Long id, Principal principal,
                                RedirectAttributes redirectAttributes) {
        try {
            Customer customer = customerService.getCustomerByEmail(principal.getName());
            Booking booking = bookingService.getBookingById(id);

            if (!booking.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
                throw new RuntimeException("You can only cancel your own bookings");
            }

            bookingService.cancelBooking(id);
            redirectAttributes.addFlashAttribute("message", "Your booking has been cancelled.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bookings";
    }
}
