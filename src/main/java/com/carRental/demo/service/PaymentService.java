package com.carRental.demo.service;

import com.carRental.demo.entity.Booking;
import com.carRental.demo.entity.Payment;
import com.carRental.demo.enums.BookingStatus;
import com.carRental.demo.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingService bookingService;

    public PaymentService(PaymentRepository paymentRepository, BookingService bookingService) {
        this.paymentRepository = paymentRepository;
        this.bookingService = bookingService;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id " + id));
    }

    public List<Payment> getPaymentsByBooking(Long bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        return paymentRepository.findByBooking(booking);
    }

    public BigDecimal getTotalPaid(Long bookingId) {
        BigDecimal total = BigDecimal.ZERO;
        for (Payment payment : getPaymentsByBooking(bookingId)) {
            if ("PAID".equals(payment.getStatus())) {
                total = total.add(payment.getAmount());
            }
        }
        return total;
    }

    public BigDecimal getBalanceOwed(Long bookingId) {
        Booking booking = bookingService.getBookingById(bookingId);
        return booking.getTotalPrice().subtract(getTotalPaid(bookingId));
    }

    public Payment addPayment(Long bookingId, Payment payment) {
        Booking booking = bookingService.getBookingById(bookingId);

        if (payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Payment amount must be above zero");
        }
        if(booking.getStatus() == BookingStatus.CANCELLED) {
            throw new RuntimeException("Cannot pay for a cancelled booking");
        }
        if (payment.getAmount().compareTo(getBalanceOwed(bookingId)) > 0) {
            throw new RuntimeException("Payment is more than the amount owed");
        }

        payment.setBooking(booking);
        payment.setStatus("PAID");
        payment.setPaidAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    public Payment refundPayment(Long id) {
        Payment payment = getPaymentById(id);
        if (!"PAID".equals(payment.getStatus())) {
            throw new RuntimeException("Only a paid payment can be refunded");
        }
        payment.setStatus("REFUNDED");
        return paymentRepository.save(payment);
    }
}