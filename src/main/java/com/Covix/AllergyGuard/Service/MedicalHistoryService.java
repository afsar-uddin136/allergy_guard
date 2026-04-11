package com.Covix.AllergyGuard.Service;

import com.Covix.AllergyGuard.Dto.MedicalHistoryDTO;
import com.Covix.AllergyGuard.Entity.*;
import com.Covix.AllergyGuard.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MedicalHistoryService {

    @Autowired
    private PersonSymptomRepository psRepo;
    @Autowired
    private AllergyRiskRepository riskRepo;

    @Autowired
    private MedicineRepository medicineRepository;

    public List<MedicalHistoryDTO> getTimeline(Person user) {
        // ১. ইউজারের সব সিম্পটম রেকর্ড নিয়ে আসা
        List<PersonSymptom> symptomsRecords = psRepo.findByPersonOrderByPsIdDesc(user);

        // ২. সিম্পটমগুলোকে তারিখ (Date) অনুযায়ী গ্রুপ করা
        // এখানে আমি ধরে নিচ্ছি আপনার ডাটাবেসে সিম্পটম ইনসার্ট হওয়ার সময় 'record_date' বা 'created_at' ছিল
        // আপনার ট্রিগার লজিক অনুযায়ী আমরা Allergy_Risk এর তারিখ ধরেও মেলাতে পারি

        Map<String, List<String>> groupedSymptoms = new LinkedHashMap<>();

        for (PersonSymptom ps : symptomsRecords) {
            // ধরে নিচ্ছি AllergyRisk থেকে তারিখ পাচ্ছি অথবা ট্রিগার দিয়ে করা
            String date = "2026-04-11"; // এখানে ডাইনামিক ডেট বসবে
            groupedSymptoms.computeIfAbsent(date, k -> new ArrayList<>()).add(ps.getSymptom().getSymptomName());
        }

        List<MedicalHistoryDTO> timeline = new ArrayList<>();

        groupedSymptoms.forEach((date, symptomsList) -> {
            // ১. ওই দিনের রিস্ক আনা
            String risk = riskRepo.findFirstByPersonIdOrderByRiskIdDesc(user.getPerson_id())
                    .map(AllergyRisk::getRiskLevel).orElse("LOW");

            // ২. ডাটাবেস থেকে ওই রিস্ক/সিম্পটমের ওষুধ খুঁজে বের করা (আমাদের আগের কুয়েরি ব্যবহার করে)
            List<Medicine> meds = medicineRepository.findSuggestions(risk, symptomsList);

            // ৩. ওষুধের নামগুলো কমা দিয়ে একটি স্ট্রিং বানানো
            String suggestionText = meds.isEmpty() ? "General Care" :
                    meds.stream().map(Medicine::getMedicineName).collect(Collectors.joining(", "));

            // ৪. DTO-তে পাস করা
            timeline.add(new MedicalHistoryDTO(date, symptomsList, risk, "30°C, High Pollen", suggestionText));
        });

        return timeline;
    }
}