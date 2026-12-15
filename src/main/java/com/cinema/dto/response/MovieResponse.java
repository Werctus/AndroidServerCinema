package com.cinema.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDate;
import java.util.Set;

@Data
@Builder
public class MovieResponse {
    private Long id;
    private String title;
    private Integer duration;
    private String ageRating;
    private LocalDate releaseDate;
    private LocalDate endDate;
    private String description;
    private String posterUrl;
    private String trailerUrl;
    private Double averageRating;
    private Long ratingCount;
    private Set<String> genres; // Отдаем только названия жанров
}