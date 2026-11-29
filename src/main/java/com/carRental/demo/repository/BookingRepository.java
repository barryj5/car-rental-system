package com.carRental.demo.repository;

import com.carRental.demo.entity.Booking;
import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByCar(Car car);

    List<Booking> findByCustomer(Customer customer);
}