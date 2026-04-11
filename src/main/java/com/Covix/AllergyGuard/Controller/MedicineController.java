package com.Covix.AllergyGuard.Controller;

import com.Covix.AllergyGuard.Entity.Medicine;
import com.Covix.AllergyGuard.Entity.Person;
import com.Covix.AllergyGuard.Service.MedicineService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/medicines")
public class MedicineController {

    @Autowired
    private MedicineService medicineService;

    @GetMapping("/suggestions")
    public List<Medicine> getSuggestions(HttpSession session) {
        Person user = (Person) session.getAttribute("user");
        if (user == null) return null;
        return medicineService.getSuggestionsForUser(user);
    }
}