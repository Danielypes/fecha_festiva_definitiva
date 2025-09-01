package com.example.holidays.service;
import com.example.holidays.domain.*;
import com.example.holidays.repo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HolidayService {
  private final CountryRepository countryRepo;
  private final HolidayRepository holidayRepo;
  private final CalendarDayRepository calendarRepo;

  public record ValidationResult(boolean holiday, String message, String name, LocalDate date) {}

  private Country getCountryOrThrow(Long countryId) {
    return countryRepo.findById(countryId)
        .orElseThrow(() -> new IllegalArgumentException("País no encontrado: " + countryId));
  }

  /** Calcula la fecha real del festivo para un año dado, según su tipo */
  private LocalDate computeHolidayDate(Holiday h, int year) {
    int mode = Optional.ofNullable(h.getType()).map(HolidayType::getMode).orElse(1);
    LocalDate date;
    if (mode == 1 || mode == 2) { // Fijo o Puente festivo
      if (h.getMonth() == null || h.getDay() == null) {
        throw new IllegalStateException("Festivo fijo sin mes/día: " + h.getName());
      }
      date = LocalDate.of(year, h.getMonth(), h.getDay());
      if (mode == 2) {
        date = EasterCalculator.nextMonday(date);
      }
    } else { // 3 o 4: basado en Pascua
      int offset = Optional.ofNullable(h.getEasterOffset()).orElse(0);
      date = EasterCalculator.easterSunday(year).plusDays(offset);
      if (mode == 4) {
        date = EasterCalculator.nextMonday(date);
      }
    }
    return date;
  }

  /** Devuelve todas las fechas de festivos del país en un año */
  private List<Map.Entry<LocalDate,String>> getHolidayDatesWithNames(Country c, int year) {
    List<Holiday> defs = holidayRepo.findByCountry(c);
    List<Map.Entry<LocalDate,String>> out = new ArrayList<>();
    for (Holiday h : defs) {
      LocalDate d = computeHolidayDate(h, year);
      out.add(Map.entry(d, h.getName()));
    }
    // eliminar duplicados por fecha conservando nombre primero
    Map<LocalDate,String> dedup = new TreeMap<>();
    for (var e : out) {
      dedup.putIfAbsent(e.getKey(), e.getValue());
    }
    return new ArrayList<>(dedup.entrySet());
  }

  public ValidationResult validate(Long countryId, LocalDate date) {
    Country country = getCountryOrThrow(countryId);
    List<Map.Entry<LocalDate,String>> holidays = getHolidayDatesWithNames(country, date.getYear());
    for (var e : holidays) {
      if (e.getKey().equals(date)) {
        return new ValidationResult(true, "Es festivo", e.getValue(), date);
      }
    }
    return new ValidationResult(false, "No es festivo", null, date);
  }

  public List<LocalDate> listHolidays(Long countryId, int year) {
    Country country = getCountryOrThrow(countryId);
    return getHolidayDatesWithNames(country, year).stream()
        .map(Map.Entry::getKey)
        .sorted()
        .toList();
  }

  @Transactional
  public boolean generateYearCalendar(Long countryId, int year) {
    Country country = getCountryOrThrow(countryId);
    Set<LocalDate> holidayDates = getHolidayDatesWithNames(country, year).stream()
        .map(Map.Entry::getKey)
        .collect(Collectors.toSet());
    LocalDate start = LocalDate.of(year, 1, 1);
    LocalDate end = LocalDate.of(year, 12, 31);
    for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
      if (calendarRepo.existsByCountryAndDate(country, d)) continue;
      boolean isHoliday = holidayDates.contains(d);
      CalendarDay.Kind kind = isHoliday
          ? CalendarDay.Kind.HOLIDAY
          : (d.getDayOfWeek().getValue() >= 6 ? CalendarDay.Kind.WEEKEND : CalendarDay.Kind.WORKDAY);
      calendarRepo.save(new CalendarDay(null, country, d, kind));
    }
    return true;
  }

  public List<CalendarDay> getYearCalendar(Long countryId, int year) {
    Country country = getCountryOrThrow(countryId);
    LocalDate start = LocalDate.of(year,1,1);
    LocalDate end = LocalDate.of(year,12,31);
    return calendarRepo.findByCountryAndDateBetween(country, start, end);
  }
}
