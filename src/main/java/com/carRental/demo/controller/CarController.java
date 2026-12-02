package com.carRental.demo.controller;

import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Review;
import com.carRental.demo.service.BranchService;
import com.carRental.demo.service.CarService;
import com.carRental.demo.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class CarController {

    private final CarService carService;
    private final ReviewService reviewService;
    public final BranchService branchService;

    public CarController(CarService carService, ReviewService reviewService, BranchService branchService){
        this.carService = carService;
        this.reviewService = reviewService;
        this.branchService = branchService;
    }

    @GetMapping("/cars")
    public String viewCars(Model model){
        List<Car> cars = carService.getAvailableCars();
        model.addAttribute("cars", cars);

        return "cars";
    }


    @GetMapping("/cars/{id}")
    public String viewCarDetails(@PathVariable Long id,Model model){
        Car car = carService.getCarById(id);
        List<Review> reviews = reviewService.getReviewsByCar(id);
        Double averageRating  = reviewService.getAverageRating(id);

        model.addAttribute("car",car);
        model.addAttribute("reviews",reviews);
        model.addAttribute("averageRating",averageRating);
        model.addAttribute("branches", branchService.getAllBranches());

        return "car-details";
    }


}
