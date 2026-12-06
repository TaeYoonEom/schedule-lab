package com.etyproject.schedulelab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ScheduleLabApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScheduleLabApplication.class, args);
    }

}
