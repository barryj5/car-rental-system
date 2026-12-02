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

    public Car saveCar(Car car) {
        String plateNumber = car.getPlateNumber();
        if (carRepository.existsByPlateNumber(plateNumber)) {
            throw new RuntimeException("A car with this plate number already exists");
        }

        return carRepository.save(car);
    }

    public void deleteCar(Long id){
        carRepository.deleteById(id);
    }

    public Car updateCar(Long id, Car updatedCar) {
        Car existing = getCarById(id);

        if (!updatedCar.getPlateNumber().equals(existing.getPlateNumber())) {
            if (carRepository.existsByPlateNumber(updatedCar.getPlateNumber())) {
                throw new RuntimeException("A car with this plate number already exists");
            }
        }

        existing.setCategory(updatedCar.getCategory());
        existing.setBranch(updatedCar.getBranch());
        existing.setMake(updatedCar.getMake());
        existing.setModel(updatedCar.getModel());
        existing.setYear(updatedCar.getYear());
        existing.setPlateNumber(updatedCar.getPlateNumber());
        existing.setColor(updatedCar.getColor());
        existing.setDailyRate(updatedCar.getDailyRate());
        existing.setStatus(updatedCar.getStatus());
        existing.setImageUrl(updatedCar.getImageUrl());

        return carRepository.save(existing);
    }

}
