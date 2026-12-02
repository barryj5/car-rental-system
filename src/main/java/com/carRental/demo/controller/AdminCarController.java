package com.carRental.demo.controller;

import com.carRental.demo.entity.Branch;
import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Category;
import com.carRental.demo.service.BranchService;
import com.carRental.demo.service.CarService;
import com.carRental.demo.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/cars")
public class AdminCarController {

    private final CarService carService;
    private final CategoryService categoryService;
    private final BranchService branchService;

    public AdminCarController(CarService carService,
                              CategoryService categoryService,
                              BranchService branchService) {
        this.carService = carService;
        this.categoryService = categoryService;
        this.branchService = branchService;
    }

    @GetMapping
    public String listCars(Model model) {
        List<Car> cars = carService.getAllCars();
        model.addAttribute("cars", cars);
        return "admin-cars";
    }

    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("car", new Car());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("branches", branchService.getAllBranches());
        return "car-form";
    }

    @PostMapping
    public String saveCar(@ModelAttribute Car car,
                          @RequestParam Long categoryId,
                          @RequestParam Long branchId,
                          Model model) {
        try {
            Category category = categoryService.getCategoryById(categoryId);
            Branch branch = branchService.getBranchById(branchId);
            car.setCategory(category);
            car.setBranch(branch);

            carService.saveCar(car);
            return "redirect:/admin/cars";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("car", car);
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("branches", branchService.getAllBranches());
        }

        return "car-form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("car", carService.getCarById(id));
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("branches", branchService.getAllBranches());
        return "car-form";
    }

    @PostMapping("/{id}")
    public String updateCar(@PathVariable Long id,
                            @ModelAttribute Car car,
                            @RequestParam Long categoryId,
                            @RequestParam Long branchId,
                            Model model) {
        try {
            Category category = categoryService.getCategoryById(categoryId);
            Branch branch = branchService.getBranchById(branchId);
            car.setCategory(category);
            car.setBranch(branch);

            carService.updateCar(id, car);
            return "redirect:/admin/cars";
        } catch (RuntimeException e) {
            model.addAttribute("car", carService.getCarById(id));
            model.addAttribute("error", e.getMessage());
            model.addAttribute("car", car);
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("branches", branchService.getAllBranches());
        }

        return "car-form";
    }

    @PostMapping("/{id}/delete")
    public String deleteCar(@PathVariable Long id, Model model) {
        try {
            carService.deleteCar(id);
            return "redirect:/admin/cars";
        } catch (RuntimeException e) {
            model.addAttribute("error",
                    "This car cannot be deleted because it has bookings or other records.");
            model.addAttribute("cars", carService.getAllCars());
        }

        return "admin-cars";
    }
}