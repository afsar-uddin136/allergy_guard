package com.Covix.AllergyGuard.Controller;

import com.Covix.AllergyGuard.Repository.AllergyRiskRepository;
import com.Covix.AllergyGuard.Repository.WeatherRepository;
import com.Covix.AllergyGuard.Service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @Autowired
    private WeatherRepository weatherRepository;

    @Autowired
    private AllergyRiskRepository riskRepository;

    @GetMapping("/current/{personId}")
    public ResponseEntity<?> getCurrentWeather(@PathVariable int personId, @RequestParam double lat, @RequestParam double lon) {

        weatherService.fetchAndSaveWeather(personId,lat, lon);

        var latestWeather = weatherRepository.findFirstByOrderByRecordDateDesc();
        var latestRisk = riskRepository.findFirstByPersonIdOrderByRiskIdDesc(personId);

        // ৩. একটি ম্যাপ তৈরি করে ডাটাগুলো পাঠানো
        Map<String, Object> response = new HashMap<>();
        response.put("weather", latestWeather);
        response.put("risk", latestRisk);

        // ৪. সরাসরি অবজেক্ট রিটার্ন করুন (এটি অটোমেটিক JSON হয়ে যাবে)
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}