package com.carRental.demo.service;

import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Maintenance;
import com.carRental.demo.repository.MaintenanceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MaintenanceService {

    private final MaintenanceRepository maintenanceRepository;
    private final CarService carService;

    public MaintenanceService(MaintenanceRepository maintenanceRepository, CarService carService){
        this.maintenanceRepository = maintenanceRepository;
        this.carService = carService;
    }

    public List<Maintenance> getAllMaintenances(){

        return maintenanceRepository.findAll();
    }

    public Maintenance getMaintenanceById(Long id){
        return maintenanceRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Maintenance not found with id " + id));
    }

    public Maintenance saveMaintenance(Maintenance maintenance){

        return maintenanceRepository.save(maintenance);
    }

    public void deleteMaintenance(Long id){
        maintenanceRepository.deleteById(id);
    }

    public List<Maintenance> getMaintenanceByCar(Long carId){
        Car car = carService.getCarById(carId);

        return maintenanceRepository.findByCar(car);
    }

    public Maintenance logMaintenance(Long carId, Maintenance maintenance) {
        Car car = carService.getCarById(carId);

        maintenance.setCar(car);
        car.setStatus("MAINTENANCE");
        carService.saveCar(car);

        return maintenanceRepository.save(maintenance);
    }
}
