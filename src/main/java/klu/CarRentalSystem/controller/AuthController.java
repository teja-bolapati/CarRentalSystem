package klu.CarRentalSystem.controller;

import java.util.Optional;

import klu.CarRentalSystem.model.AppUser;
import klu.CarRentalSystem.model.LoginForm;
import klu.CarRentalSystem.model.RegisterForm;
import klu.CarRentalSystem.repository.AppUserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    private final AppUserRepository userRepository;

    public AuthController(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LoginForm form, HttpSession session, RedirectAttributes redirectAttributes) {
        Optional<AppUser> user = userRepository.findByUsername(form.getUsername());
        if (user.isEmpty() || !user.get().getPassword().equals(form.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password.");
            return "redirect:/login";
        }

        session.setAttribute("userId", user.get().getId());
        session.setAttribute("username", user.get().getUsername());
        session.setAttribute("fullName", user.get().getFullName());
        session.setAttribute("role", user.get().getRole());

        redirectAttributes.addFlashAttribute("success", "Welcome back, " + user.get().getFullName() + ".");
        return "redirect:/";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute RegisterForm form, RedirectAttributes redirectAttributes) {
        if (userRepository.findByUsername(form.getUsername()).isPresent()) {
            redirectAttributes.addFlashAttribute("error", "That username is already taken.");
            return "redirect:/register";
        }

        AppUser user = new AppUser();
        user.setFullName(form.getFullName());
        user.setUsername(form.getUsername());
        user.setPassword(form.getPassword());
        user.setRole("USER");
        userRepository.save(user);

        redirectAttributes.addFlashAttribute("success", "Account created. Please log in.");
        return "redirect:/login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "You have been logged out.");
        return "redirect:/login";
    }

    @ModelAttribute
    public void addAuthDefaults(Model model, HttpSession session) {
        model.addAttribute("sessionRole", session.getAttribute("role"));
        model.addAttribute("sessionFullName", session.getAttribute("fullName"));
        model.addAttribute("sessionUsername", session.getAttribute("username"));
    }
}
