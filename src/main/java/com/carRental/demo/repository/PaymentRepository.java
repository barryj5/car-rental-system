package com.carRental.demo.repository;

import com.carRental.demo.entity.Booking;
import com.carRental.demo.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment,Long> {
    List<Payment> findByBooking(Booking booking);
}
