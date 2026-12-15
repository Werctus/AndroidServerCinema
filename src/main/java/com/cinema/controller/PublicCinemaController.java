package com.cinema.controller;

import com.cinema.dto.response.CinemaResponse;
import com.cinema.repository.CinemaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/public/cinemas")
@RequiredArgsConstructor
public class PublicCinemaController {

    private final CinemaRepository cinemaRepository;

    @GetMapping
    public ResponseEntity<List<CinemaResponse>> getAllCinemas() {
        List<CinemaResponse> cinemas = cinemaRepository.findAll().stream()
                .map(c -> CinemaResponse.builder()
                        .id(c.getId())
                        .name(c.getName())
                        .address(c.getAddress())
                        .latitude(c.getLatitude())
                        .longitude(c.getLongitude())
                        .phone(c.getPhone())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(cinemas);
    }
}
