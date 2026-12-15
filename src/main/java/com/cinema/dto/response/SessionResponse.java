package com.cinema.dto.response;

import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
public class SessionResponse {
    private Long id;
    private Long movieId;
    private String movieTitle;
    private Long hallId;
    private String hallName;
    private String cinemaName;
    private LocalDateTime startTime; // Начало сеанса
    private LocalDateTime endTime;   // Окончание сеанса
    private BigDecimal price;
    private BigDecimal vipPrice;
    private Set<Long> vipSeatIds;
    private String format;
    private Integer duration; // Нужно для расчета конца сеанса
}