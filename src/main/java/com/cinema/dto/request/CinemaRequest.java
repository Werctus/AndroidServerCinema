package com.cinema.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CinemaRequest {
    @NotBlank(message = "Название кинотеатра обязательно")
    private String name;

    @NotBlank(message = "Адрес обязателен")
    private String address;

    @NotNull(message = "Широта обязательна")
    private Double latitude;

    @NotNull(message = "Долгота обязательна")
    private Double longitude;

    private String phone;
}
