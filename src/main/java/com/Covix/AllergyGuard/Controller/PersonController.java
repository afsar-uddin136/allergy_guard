package com.Covix.AllergyGuard.Controller;

import com.Covix.AllergyGuard.Entity.AllergyRisk;
import com.Covix.AllergyGuard.Entity.Person;
import com.Covix.AllergyGuard.Repository.AllergyRiskRepository;
import com.Covix.AllergyGuard.Service.PersonService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class PersonController {

    @Autowired
    private PersonService service;

    @Autowired
    private AllergyRiskRepository riskRepo;

    // Show the registration form
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("person", new Person());
        return "register";
    }

    // Process registration data
    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute("person") Person person, Model model) {
        String result = service.register(person);

        // If registration is successful, redirect to login page
        if (result.equals("Success")) {
            return "redirect:/login";
        }

        // If error occurs, stay on register page and show error message
        model.addAttribute("error", result);
        model.addAttribute("person", person);
        return "register";
    }

    // Show the login form
    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    // Process login credentials
    @PostMapping("/login-process")
    public String loginProcess(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {

        Person p = service.login(email, password);

        if (p != null) {
            // Save the entire Person object in the server-side session
            session.setAttribute("user", p);
            return "redirect:/dashboard";
        }

        // Show error if authentication fails
        model.addAttribute("error", "Invalid email or password");
        return "login";
    }

    // Secure Dashboard route
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        // Retrieve the logged-in user from the session
        Person p = (Person) session.getAttribute("user");

        // If no user is in session, redirect to login page for security
        if (p == null) return "redirect:/login";

        // Fetch the latest allergy risk for this specific person
        String riskStatus = riskRepo.findFirstByPersonIdOrderByRiskIdDesc(p.getPerson_id())
                .map(AllergyRisk::getRiskLevel)
                .orElse("LOW");

        // Pass user details to the Thymeleaf template
        model.addAttribute("name", p.getName());
        model.addAttribute("age", p.getAge());
        model.addAttribute("riskStatus", riskStatus);

        /* CRITICAL UPDATE:
           Pass the person_id to the model so JavaScript can save it
           in LocalStorage for future API calls.
        */
        model.addAttribute("userId", p.getPerson_id());

        return "dashboard";
    }

    // Invalidate session and logout the user
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Destroy session on the server
        return "redirect:/login";
    }
}