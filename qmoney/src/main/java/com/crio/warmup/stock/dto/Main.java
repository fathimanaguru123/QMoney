package com.crio.warmup.stock.dto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Main {
    public static void main(String args[]){

        LocalDate endDate = LocalDate.parse("2021-12-19");
        
        LocalDate currentDate = LocalDate.parse("2020-12-18");
        
        
        double year = currentDate.until(endDate, ChronoUnit.DAYS)/365.24;
        
        System.out.println(year);
        
        }
}
