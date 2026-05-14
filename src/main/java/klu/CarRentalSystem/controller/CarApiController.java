package klu.CarRentalSystem.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import klu.CarRentalSystem.model.Car;
import klu.CarRentalSystem.repository.CarRepository;

@RestController
@RequestMapping("/api/cars")
@CrossOrigin(origins = "http://localhost:3000")
public class CarApiController {

    private final CarRepository carRepository;

    public CarApiController(CarRepository carRepository) {
        this.carRepository = carRepository;
    }

    // GET ALL CARS
    @GetMapping
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    // ADD CAR
    @PostMapping
    public Car addCar(@RequestBody Car car) {
        return carRepository.save(car);
    }
}