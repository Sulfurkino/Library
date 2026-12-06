package dto;

import java.time.LocalDate;

public record SearchQuery(String namePart,
                          Integer minYear,
                          Integer maxYear,
                          Boolean isAvailable,
                          int page,
                          int pageSize,
                          LocalDate deadline) {
}
//TODO - НА КАЖДЫЙ ПАРАМЕТР ДОБАВИТЬ ТЕСТ В MANAGER VALIDATION TEST
