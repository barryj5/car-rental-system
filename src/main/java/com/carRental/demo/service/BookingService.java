package com.carRental.demo.service;

import com.carRental.demo.entity.Booking;
import com.carRental.demo.entity.Branch;
import com.carRental.demo.entity.Car;
import com.carRental.demo.entity.Customer;
import com.carRental.demo.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CarService carService;
    private final CustomerService customerService;
    private final BranchService branchService;

    public BookingService(BookingRepository bookingRepository, CarService carService,
                          CustomerService customerService, BranchService branchService) {
        this.bookingRepository = bookingRepository;
        this.carService = carService;
        this.customerService = customerService;
        this.branchService = branchService;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found with id " + id));
    }

    public List<Booking> getBookingsByCar(Long carId) {
        Car car = carService.getCarById(carId);
        return bookingRepository.findByCar(car);
    }

    public List<Booking> getBookingsByCustomer(Long customerId) {
        Customer customer = customerService.getCustomerById(customerId);
        return bookingRepository.findByCustomer(customer);
    }

    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }

    public Booking createBooking(Booking booking, Long carId, Long customerId,
                                 Long pickupBranchId, Long returnBranchId) {
        Car car = carService.getCarById(carId);
        Customer customer = customerService.getCustomerById(customerId);
        Branch pickupBranch = branchService.getBranchById(pickupBranchId);
        Branch returnBranch = branchService.getBranchById(returnBranchId);

        if (booking.getEndDate().isBefore(booking.getStartDate()) || booking.getEndDate().isEqual(booking.getStartDate())) {
            throw new RuntimeException("End date must be after start date");
        }
        if (booking.getStartDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Start date cannot be in the past");
        }

        long days = ChronoUnit.DAYS.between(booking.getStartDate(), booking.getEndDate());
        BigDecimal totalPrice = car.getDailyRate().multiply(BigDecimal.valueOf(days));

        booking.setCar(car);
        booking.setCustomer(customer);
        booking.setPickupBranch(pickupBranch);
        booking.setReturnBranch(returnBranch);
        booking.setTotalPrice(totalPrice);
        booking.setStatus("PENDING");
        booking.setCreatedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    public Booking cancelBooking(Long id) {
        Booking booking = getBookingById(id);
        if (booking.getStatus().equals("COMPLETED") || booking.getStatus().equals("CANCELLED")) {
            throw new RuntimeException("This booking cannot be cancelled");
        }
        booking.setStatus("CANCELLED");
        return bookingRepository.save(booking);
    }
}