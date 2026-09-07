package com.example.demo.car;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

/**
 * Controller used for basic CRUD operations revolving the car class.
 */
@RestController
public class CarController {
    ArrayList<Car> cars = new ArrayList<>();

    @GetMapping("/car/{numOfTires}")
    public ArrayList<Car> getAllCarsByNumOfWheels(@PathVariable int numOfTires) {
        ArrayList<Car> result = new ArrayList<>();
        for (int i = 0; i < cars.size(); i++) {
            if (cars.get(i).getNumOfWheels() == numOfTires) {
                result.add(cars.get(i));
            }
        }
        return result;
    }

    @GetMapping("/car/cars")
    public ArrayList<Car> getAllCars() {
        return cars;
    }

    @PostMapping("/car")
    public String createCar(@RequestBody Car car) {
        cars.add(car);
        return "New " + car.getModel() + " was added";
    }

    @PutMapping("car/{model}")
    public Car updateCar(@PathVariable String model, @RequestBody Car car) {
        for (int i = 0; i < cars.size(); i++) { // TODO: hashing would be better
            if (cars.get(i).getModel().equals(car.getModel())) {
                cars.remove(i);
                cars.add(car);
                break;
            }
        }
        return car;
    }

    @DeleteMapping("car/{model}")
    public void deleteCar(@PathVariable String model) {
        for (int i = 0; i < cars.size(); i++) {
            if (cars.get(i).getModel().equals(model)) {
                cars.remove(i);
                return;
            }
        }
    }
}
