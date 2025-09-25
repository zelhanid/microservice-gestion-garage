package com.sid.microservicegestiongarage.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record OpeningTimeDTO(
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime) {
}