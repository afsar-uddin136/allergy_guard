package com.Covix.AllergyGuard.Service;

import com.Covix.AllergyGuard.Dto.GeocodingResponse;
import com.Covix.AllergyGuard.Dto.OpenWeatherResponse;
import com.Covix.AllergyGuard.Entity.Weather;
import com.Covix.AllergyGuard.Repository.WeatherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class WeatherService {

    @Autowired
    private WeatherRepository weatherRepository;

    @Value("${weather.api.key}")
    private String apiKey;

    @Value("${weather.api.url}")
    private String apiUrl;


    // ১. কোঅর্ডিনেট থেকে এলাকার নাম বের করার মেথড
    public String getCityName(double lat, double lon) {
        try {
            String geoUrl = "http://api.openweathermap.org/geo/1.0/reverse?lat=" + lat + "&lon=" + lon + "&limit=1&appid=" + apiKey;
            RestTemplate restTemplate = new RestTemplate();

            // জিও এপিআই একটি লিস্ট রিটার্ন করে
            GeocodingResponse[] responses = restTemplate.getForObject(geoUrl, GeocodingResponse[].class);

            if (responses != null && responses.length > 0) {
                return responses[0].getName();
            }
        } catch (Exception e) {
            System.out.println("Error fetching city name: " + e.getMessage());
        }
        return "Unknown Location";
    }


    public String getLiveAQI(double lat, double lon) {
        try {

            String aqiUrl = "http://api.openweathermap.org/data/2.5/air_pollution?lat=" + lat + "&lon=" + lon + "&appid=" + apiKey;

            RestTemplate restTemplate = new RestTemplate();

            Map<String, Object> response = restTemplate.getForObject(aqiUrl, Map.class);

            if (response != null && response.containsKey("list")) {

                List<Map<String, Object>> list = (List<Map<String, Object>>) response.get("list");
                Map<String, Object> main = (Map<String, Object>) list.get(0).get("main");

                int aqiIndex = (int) main.get("aqi"); // ১ থেকে ৫ এর মান


                switch (aqiIndex) {
                    case 1: return "25";  // Excellent
                    case 2: return "65";  // Fair
                    case 3: return "125"; // Moderate
                    case 4: return "185"; // Unhealthy
                    case 5: return "300"; // Hazardous
                    default: return "0";
                }
            }
        } catch (Exception e) {
            System.out.println("AQI Fetch Error: " + e.getMessage());
        }
        return "0";
    }


    public void fetchAndSaveWeather(int personId,double lat,double lon){
        String locationName = getCityName(lat, lon);

        String url = apiUrl + lat + "&lon=" + lon + "&appid=" + apiKey + "&units=metric";

        RestTemplate restTemplate = new RestTemplate();
        OpenWeatherResponse response = restTemplate.getForObject(url, OpenWeatherResponse.class);

        if(response != null){
            double currentTemp = response.getMain().getTemp();
            double currentHum = response.getMain().getHumidity();

            Weather weather = weatherRepository.findByPersonIdAndLocationName(personId, locationName);

            if (weather == null) {
                weather = new Weather();
                weather.setPersonId(personId); // শুধুমাত্র নতুন রেকর্ড হলে আইডি সেট হবে
                weather.setLocationName(locationName);
            }
            weather.setPersonId(personId);
            weather.setTemperature(response.getMain().getTemp());
            weather.setHumidity(response.getMain().getHumidity());
            weather.setLatitude(lat);
            weather.setLongitude(lon);
            String liveAQI = getLiveAQI(lat, lon);
            weather.setAirQuality(liveAQI);
            String predictedPollen = predictPollenLevel(currentTemp, currentHum);
            weather.setPollen_level(predictedPollen);
            weather.setRecordDate(LocalDateTime.now());

            weatherRepository.save(weather);
        }
    }

    private String predictPollenLevel(double temp, double humidity) {
        // বৈজ্ঞানিক প্রক্সি মডেল লজিক
        if (temp > 28 && humidity < 60) {
            return "HIGH"; // শুষ্ক এবং গরম আবহাওয়া পোলেন ছড়ানোর জন্য আদর্শ
        } else if (temp > 22 && humidity < 80) {
            return "MODERATE"; // মাঝারি তাপমাত্রায় পোলেন লেভেল স্বাভাবিক থাকে
        } else if (humidity > 85) {
            return "LOW"; // বৃষ্টি বা অতিরিক্ত আর্দ্রতায় পোলেন ভারী হয়ে নিচে পড়ে যায়
        } else {
            return "LOW"; // অন্যান্য অবস্থায় রিস্ক কম ধরা হয়েছে
        }
    }


}