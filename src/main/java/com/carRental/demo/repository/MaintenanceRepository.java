package com.carRental.demo.repository;

import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRepository extends JpaRepository<Maintenance,Long> {
    List<Maintenance> findByCar(Car car);
}
