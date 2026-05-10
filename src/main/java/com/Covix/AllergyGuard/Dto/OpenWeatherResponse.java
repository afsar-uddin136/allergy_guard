package com.Covix.AllergyGuard.Dto;

import com.sun.tools.javac.Main;
import lombok.Data;
@Data
public class OpenWeatherResponse {
    private Main main;
    private String name;

    @Data
    public static class Main{
        private double temp;
        private double humidity;
    }

}
