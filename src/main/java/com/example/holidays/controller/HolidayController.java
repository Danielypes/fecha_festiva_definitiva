package com.example.holidays.controller;

import com.example.holidays.domain.CalendarDay;
import com.example.holidays.service.HolidayService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HolidayController {

    private final HolidayService service;

    @GetMapping("/holidays/validate")
    public Map<String, Object> validate(
            @RequestParam Long countryId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        try {
            var res = service.validate(countryId, date);
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("holiday", res.holiday());
            m.put("message", res.message());
            m.put("name", res.name());
            m.put("date", res.date() != null ? res.date().toString() : null);
            return m;
        } catch (IllegalArgumentException e) {
            return Map.of("error", e.getMessage());
        } catch (Exception e) {
            return Map.of("error", "Internal server error: " + e.getMessage());
        }
    }

    @GetMapping("/holidays/{countryId}/{year}")
    public List<String> list(@PathVariable Long countryId, @PathVariable int year) {
        return service.listHolidays(countryId, year)
                .stream()
                .map(LocalDate::toString)
                .toList();
    }

    @PostMapping("/calendar/generate")
    public Map<String, Object> generate(@RequestParam Long countryId, @RequestParam int year) {
        boolean ok = service.generateYearCalendar(countryId, year);
        return Map.of("success", ok);
    }

    @GetMapping("/calendar/{countryId}/{year}")
    public List<CalendarDay> calendar(@PathVariable Long countryId, @PathVariable int year) {
        return service.getYearCalendar(countryId, year);
    }
}

