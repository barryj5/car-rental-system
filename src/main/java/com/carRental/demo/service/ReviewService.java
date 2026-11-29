package com.carRental.demo.service;

import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Customer;
import com.carRental.demo.entity.Review;
import com.carRental.demo.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final CarService carService;
    private final CustomerService customerService;

    public ReviewService(ReviewRepository reviewRepository, CarService carService, CustomerService customerService) {
        this.reviewRepository = reviewRepository;
        this.carService = carService;
        this.customerService = customerService;
    }

    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    public Review getReviewById(Long id) {
        return reviewRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Review not found with id " + id));
    }

    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }

    public Review addReview(Review review, Long carId, Long customerId) {
        Car car = carService.getCarById(carId);
        Customer customer = customerService.getCustomerById(customerId);

        int rating = review.getRating();
        if (rating > 5 || rating < 1) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        review.setCar(car);
        review.setCustomer(customer);
        review.setCreatedAt(LocalDateTime.now());

        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByCar(Long carId) {
        Car car = carService.getCarById(carId);
        return reviewRepository.findByCar(car);
    }

    public List<Review> getReviewsByCustomer(Long customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        return reviewRepository.findByCustomer(customer);
    }

    public Double getAverageRating(Long carId) {
        Car car = carService.getCarById(carId);
        List<Review> reviews = reviewRepository.findByCar(car);

        if (reviews.isEmpty()) {
            return 0.0;
        }

        double totalRating = 0;
        for (Review review : reviews) {
            totalRating += review.getRating();
        }

        return totalRating / reviews.size();
    }
}