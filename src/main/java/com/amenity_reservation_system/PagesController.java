package com.amenity_reservation_system;

import java.util.Set;

import javax.servlet.http.HttpSession;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

import com.amenity_reservation_system.model.Reservation;
import com.amenity_reservation_system.model.User;
import com.amenity_reservation_system.service.ReservationService;
import com.amenity_reservation_system.service.UserService;

@Controller
public class PagesController {

    final UserService userService;
    final ReservationService reservationService;

    public PagesController(UserService userService, ReservationService reservationService) {
        this.userService = userService;
        this.reservationService = reservationService;
    }

    @GetMapping("/")
    public String index(Model model) {
        return "index";
    }

    @GetMapping("/reservations")
    public String reservations(Model model, HttpSession session) {
        UserDetails principal = (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String name = principal.getUsername();
        User user = userService.getUserByUsername(name);

        // This should always be the case
        if (user != null) {
            session.setAttribute("user", user);

            // Empty reservation object in case the user creates a new reservation
            Reservation reservation = new Reservation();
            model.addAttribute("reservation", reservation);

            return "reservations";
        }

        return "index";
    }

    @PostMapping("/reservations-submit")
    public String reservationsSubmit(
            @ModelAttribute Reservation reservation,
            Model model,
            @SessionAttribute("user") User user) {

        reservation.setUser(user);
        reservationService.create(reservation);

        Set<Reservation> userReservations = user.getReservations();
        userReservations.add(reservation);
        user.setReservations(userReservations);
        userService.update(user.getId(), user);

        return "redirect:/reservations";
    }
    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        try {
            userService.create(user);
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed: " + e.getMessage());
            return "register";
        }
    }
    @GetMapping("/admin")
    public String admin(Model model, HttpSession session) {
        User admin = (User) session.getAttribute("admin");
        if (admin == null || !"admin".equals(admin.getUsername())) {
            return "redirect:/admin-login";
        }

        model.addAttribute("reservations", reservationService.findAll());
        return "admin";
    }
    @GetMapping("/admin-login")
    public String showAdminLoginForm(Model model) {
        model.addAttribute("error", false); // no error initially
        return "admin-login";
    }

    @PostMapping("/admin-login")
    public String handleAdminLogin(@RequestParam String username, 
                                  @RequestParam String password,
                                  Model model,
                                  HttpSession session) {
        if ("admin".equals(username) && "admin".equals(password)) {
            // Store admin user in session (basic auth simulation)
            session.setAttribute("admin", new User("admin", "admin", ""));
            return "redirect:/admin";
        } else {
            model.addAttribute("error", true);
            return "admin-login";
        }
    }
}
