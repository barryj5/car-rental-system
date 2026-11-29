package com.carRental.demo.repository;

import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Customer;
import com.carRental.demo.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review,Long> {
    List<Review> findByCar(Car car);
    List<Review> findByCustomer(Customer customer);
}
