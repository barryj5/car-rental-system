package com.carRental.demo.controller;

import com.carRental.demo.entity.Car;
import com.carRental.demo.service.CarService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class CarController {

    private final CarService carService;

    public CarController(CarService carService){
        this.carService = carService;
    }

    @GetMapping("/cars")
    public String viewCars(Model model){
        List<Car> cars = carService.getAvailableCars();
        model.addAttribute("cars", cars);

        return "cars";
    }


}
