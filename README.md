# 🛡️ Allergy Guard: Real-Time Personalized Allergy Risk Assessment System

An AI-powered and data-driven web application designed to predict and monitor personalized allergy risks. By integrating live environmental data (AQI, Temperature, Humidity) with an **Environmental Proxy Model** for pollen estimation and user symptom tracking, **Allergy Guard** provides actionable health insights to sensitive individuals.

## 🚀 Core Features

- **Real-Time Weather Integration:** Fetches live temperature and humidity using the OpenWeatherMap API.
- **Dynamic AQI Mapping:** Converts standard API air pollution indexes (1-5) into a globally recognized qualitative/quantitative scale (0-500 AQI).
- **Environmental Proxy Model:** A computational phenology model that uses real-time temperature and humidity as proxy variables to dynamically predict pollen levels (`LOW`, `MODERATE`, `HIGH`) without expensive hardware sensors.
- **User-Specific Risk Calculation:** Implements a localized database trigger system to calculate personalized allergy risks for multiple users concurrently under identical weather conditions.
- **Symptom Tracker & Care Plan:** Allows users to log symptoms (Sneezing, Itching, Rashes, Breathing Issues) to update their current risk profiles and receive tailored medicine/doctor recommendations.

---

## 🛠️ Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Data JPA
- **Database:** MySQL (with Custom Relational Triggers)
- **Frontend:** HTML5, Thymeleaf, JavaScript (ES6+), CSS3 (Modern Dark Theme)
- **APIs Used:** OpenWeatherMap API (Current Weather & Air Pollution API)

---
## Output
<img width="1437" height="704" alt="Screenshot 2026-05-19 at 6 15 09 PM" src="https://github.com/user-attachments/assets/d2a68464-d210-47be-b881-a90bbd25d5b1" />
