package com.carRental.demo.service;

import com.carRental.demo.entity.Car;
import com.carRental.demo.repository.CarRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CarService {

    private final CarRepository carRepository;

    public CarService(CarRepository carRepository){
        this.carRepository = carRepository;
    }

    public List<Car> getAllCars(){
        return carRepository.findAll();
    }

    public List<Car> getAvailableCars(){
        return carRepository.findByStatus("AVAILABLE");
    }

    public Car getCarById(Long id){
        return carRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Car not found with id " + id));
    }

    public Car saveCar(Car car){
        return carRepository.save(car);
    }

    public void deleteCar(Long id){
        carRepository.deleteById(id);
    }
}
