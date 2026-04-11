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

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("person", new Person());
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(@ModelAttribute("person") Person person, Model model) {
        String result = service.register(person);
        if (result.equals("Success")) {
            return "redirect:/login";
        }
        // এরর হলে মেসেজ এবং অবজেক্ট দুটোই ফেরত পাঠাতে হবে
        model.addAttribute("error", result);
        model.addAttribute("person", person);
        return "register";
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login-process")
    public String loginProcess(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {

        Person p = service.login(email, password);

        if (p != null) {
            session.setAttribute("user", p);
            // এখানে '/dashboard' হবে, কারণ আপনার মেথড ম্যাপ করা আছে '/dashboard'-এ
            return "redirect:/dashboard";
        }

        model.addAttribute("error", "Invalid email or password");
        return "login";
    }

    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        Person p = (Person) session.getAttribute("user");
        if (p == null) return "redirect:/login";

        // ১. ট্রিগার দ্বারা তৈরি করা লেটেস্ট রিস্ক বের করা
        String riskStatus = riskRepo.findFirstByPersonIdOrderByRiskIdDesc(p.getPerson_id())
                .map(AllergyRisk::getRiskLevel) // এটি এখন getRiskLevel() হবে, getRisk_level() নয়
                .orElse("LOW"); // ডেটা না থাকলে ডিফল্ট LOW দেখাবে

        model.addAttribute("name", p.getName());
        model.addAttribute("age", p.getAge());
        model.addAttribute("riskStatus", riskStatus); // এটি ড্যাশবোর্ডে যাবে

        return "dashboard";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}