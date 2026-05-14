package klu.CarRentalSystem.controller;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import klu.CarRentalSystem.model.AppUser;
import klu.CarRentalSystem.model.Booking;
import klu.CarRentalSystem.model.Car;
import klu.CarRentalSystem.repository.AppUserRepository;
import klu.CarRentalSystem.repository.BookingRepository;
import klu.CarRentalSystem.repository.CarRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class RentalController {

    private final CarRepository carRepository;
    private final BookingRepository bookingRepository;
    private final AppUserRepository userRepository;

    public RentalController(CarRepository carRepository, BookingRepository bookingRepository, AppUserRepository userRepository) {
        this.carRepository = carRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            Model model,
            HttpSession session) {
        List<Car> cars = carRepository.findAll();
        Set<Long> unavailableCarIds = new HashSet<>();

        if (startDate != null && endDate != null && !endDate.isBefore(startDate)) {
            for (Car car : cars) {
                boolean unavailable = !bookingRepository
                        .findByCar_IdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(car.getId(), startDate, endDate)
                        .isEmpty();
                if (unavailable) {
                    unavailableCarIds.add(car.getId());
                }
            }
        }

        model.addAttribute("cars", cars);
        model.addAttribute("unavailableCarIds", unavailableCarIds);
        model.addAttribute("selectedStartDate", startDate);
        model.addAttribute("selectedEndDate", endDate);
        model.addAttribute("isLoggedIn", session.getAttribute("userId") != null);
        model.addAttribute("isAdmin", isAdmin(session));
        model.addAttribute("isUser", isUser(session));
        return "index";
    }

    @GetMapping("/admin/cars/new")
    public String addPage(HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Admin login is required to add a new car.");
            return "redirect:/login";
        }
        return "add";
    }

    @PostMapping("/admin/cars")
    public String saveCar(@ModelAttribute Car car, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isAdmin(session)) {
            redirectAttributes.addFlashAttribute("error", "Only admins can add cars.");
            return "redirect:/login";
        }

        carRepository.save(car);
        redirectAttributes.addFlashAttribute("success", "Car added successfully.");
        return "redirect:/";
    }

    @PostMapping("/bookings")
    public String createBooking(
            @RequestParam Long carId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!isUser(session)) {
            redirectAttributes.addFlashAttribute("error", "Please log in as a user to make a booking.");
            return "redirect:/login";
        }

        if (endDate.isBefore(startDate)) {
            redirectAttributes.addFlashAttribute("error", "End date cannot be before start date.");
            return "redirect:/?startDate=" + startDate + "&endDate=" + endDate;
        }

        Optional<Car> carOptional = carRepository.findById(carId);
        Optional<AppUser> userOptional = getCurrentUser(session);
        if (carOptional.isEmpty() || userOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Unable to create the booking.");
            return "redirect:/";
        }

        boolean unavailable = !bookingRepository
                .findByCar_IdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(carId, startDate, endDate)
                .isEmpty();

        if (unavailable) {
            redirectAttributes.addFlashAttribute("error", "That car is not available for the selected dates.");
            return "redirect:/?startDate=" + startDate + "&endDate=" + endDate;
        }

        long rentalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        double totalPrice = rentalDays * carOptional.get().getPricePerDay();

        Booking booking = new Booking();
        booking.setCar(carOptional.get());
        booking.setUser(userOptional.get());
        booking.setStartDate(startDate);
        booking.setEndDate(endDate);
        booking.setRentalDays(rentalDays);
        booking.setTotalPrice(totalPrice);
        booking.setStatus("CONFIRMED");
        bookingRepository.save(booking);

        redirectAttributes.addFlashAttribute(
                "success",
                "Booking confirmed for " + rentalDays + " day(s). Total price: Rs " + String.format("%.2f", totalPrice));
        return "redirect:/history";
    }

    @GetMapping("/history")
    public String history(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isUser(session)) {
            redirectAttributes.addFlashAttribute("error", "Please log in as a user to view booking history.");
            return "redirect:/login";
        }

        Optional<AppUser> currentUser = getCurrentUser(session);
        if (currentUser.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please log in again.");
            return "redirect:/login";
        }

        model.addAttribute("bookings", bookingRepository.findByUser_IdOrderByStartDateDesc(currentUser.get().getId()));
        model.addAttribute("isAdmin", isAdmin(session));
        model.addAttribute("isUser", isUser(session));
        return "history";
    }

    @ModelAttribute
    public void addSessionModel(Model model, HttpSession session) {
        model.addAttribute("sessionRole", session.getAttribute("role"));
        model.addAttribute("sessionFullName", session.getAttribute("fullName"));
        model.addAttribute("sessionUsername", session.getAttribute("username"));
    }

    private boolean isAdmin(HttpSession session) {
        return "ADMIN".equals(session.getAttribute("role"));
    }

    private boolean isUser(HttpSession session) {
        return "USER".equals(session.getAttribute("role"));
    }

    private Optional<AppUser> getCurrentUser(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (!(userId instanceof Long)) {
            return Optional.empty();
        }
        return userRepository.findById((Long) userId);
    }
}
