package com.Covix.AllergyGuard.Service;

import com.Covix.AllergyGuard.Entity.*;
import com.Covix.AllergyGuard.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MedicineService {

    @Autowired
    private MedicineRepository medicineRepo;
    @Autowired
    private AllergyRiskRepository riskRepo;
    @Autowired
    private PersonSymptomRepository psRepo;

    public List<Medicine> getSuggestionsForUser(Person user) {
        // ১. ইউজারের লেটেস্ট রিস্ক লেভেল আনা
        String currentRisk = riskRepo.findFirstByPersonIdOrderByRiskIdDesc(user.getPerson_id())
                .map(AllergyRisk::getRiskLevel)
                .orElse("LOW");

        // ২. ইউজারের আজকের সিম্পটমগুলোর নাম বের করা
        List<String> userSymptoms = psRepo.findByPerson(user).stream()
                .map(ps -> ps.getSymptom().getSymptomName())
                .collect(Collectors.toList());

        // ৩. ডাটাবেস থেকে ম্যাচিং ওষুধ নিয়ে আসা
        return medicineRepo.findSuggestions(currentRisk, userSymptoms);
    }
}