package klu.CarRentalSystem;

import klu.CarRentalSystem.model.AppUser;
import klu.CarRentalSystem.model.Booking;
import klu.CarRentalSystem.model.Car;
import klu.CarRentalSystem.repository.AppUserRepository;
import klu.CarRentalSystem.repository.BookingRepository;
import klu.CarRentalSystem.repository.CarRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class App {
    public static void main(String[] args) {
        SpringApplication.run(App.class, args);
    }

    @Bean
    public org.springframework.boot.CommandLineRunner seedData(
            CarRepository carRepository,
            AppUserRepository userRepository,
            BookingRepository bookingRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(createUser("Admin User", "admin", "admin123", "ADMIN"));
                userRepository.save(createUser("Rahul Sharma", "rahul", "user123", "USER"));
                userRepository.save(createUser("Priya Nair", "priya", "user123", "USER"));
            }

            if (carRepository.count() == 0) {
                carRepository.save(createCar("Toyota", "Innova Crysta", "SUV", 4800));
                carRepository.save(createCar("Honda", "City", "Sedan", 3200));
                carRepository.save(createCar("Hyundai", "i20", "Hatchback", 2600));
                carRepository.save(createCar("BMW", "5 Series", "Luxury", 8800));
            }

            if (bookingRepository.count() == 0) {
                AppUser rahul = userRepository.findByUsername("rahul").orElse(null);
                Car city = carRepository.findAll().stream()
                        .filter(car -> "City".equals(car.getModel()))
                        .findFirst()
                        .orElse(null);

                if (rahul != null && city != null) {
                    Booking booking = new Booking();
                    booking.setUser(rahul);
                    booking.setCar(city);
                    booking.setStartDate(java.time.LocalDate.now().plusDays(1));
                    booking.setEndDate(java.time.LocalDate.now().plusDays(3));
                    booking.setRentalDays(3);
                    booking.setTotalPrice(9600);
                    booking.setStatus("CONFIRMED");
                    bookingRepository.save(booking);
                }
            }
        };
    }

    private Car createCar(String brand, String model, String type, double pricePerDay) {
        Car car = new Car();
        car.setBrand(brand);
        car.setModel(model);
        car.setType(type);
        car.setPricePerDay(pricePerDay);
        return car;
    }

    private AppUser createUser(String fullName, String username, String password, String role) {
        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        return user;
    }
}
