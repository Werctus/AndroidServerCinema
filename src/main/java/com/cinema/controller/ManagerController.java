package com.cinema.controller;

import com.cinema.dto.request.MovieRequest;
import com.cinema.dto.request.SessionRequest;
import com.cinema.dto.response.HallResponse;
import com.cinema.dto.response.MovieResponse;
import com.cinema.dto.response.SessionResponse;
import com.cinema.dto.response.SessionSeatsResponse;
import com.cinema.repository.HallRepository;
import com.cinema.repository.SeatRepository;
import com.cinema.service.MovieService;
import com.cinema.service.SessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/manager")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
public class ManagerController {

    private final MovieService movieService;
    private final SessionService sessionService;
    private final HallRepository hallRepository;
    private final SeatRepository seatRepository;

    // Список активных залов для составления расписания
    @GetMapping("/halls")
    public ResponseEntity<List<HallResponse>> getActiveHalls() {
        List<HallResponse> halls = hallRepository.findByIsActiveTrue().stream()
                .map(h -> HallResponse.builder()
                        .id(h.getId())
                        .name(h.getName())
                        .capacity(h.getCapacity())
                        .description(h.getDescription())
                        .isActive(h.getIsActive())
                        .cinemaId(h.getCinema() != null ? h.getCinema().getId() : null)
                        .cinemaName(h.getCinema() != null ? h.getCinema().getName() : null)
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(halls);
    }

    // Получить схему мест конкретного зала (для назначения VIP мест при создании сеанса)
    @GetMapping("/halls/{id}/seats")
    public ResponseEntity<List<SessionSeatsResponse.SeatDto>> getHallSeats(@PathVariable Long id) {
        List<SessionSeatsResponse.SeatDto> seats = seatRepository
                .findByHallIdOrderByRowNumberAscSeatNumberAsc(id)
                .stream()
                .map(s -> SessionSeatsResponse.SeatDto.builder()
                        .id(s.getId())
                        .rowNumber(s.getRowNumber())
                        .seatNumber(s.getSeatNumber())
                        .seatType(s.getSeatType() != null ? s.getSeatType() : "STANDARD")
                        .isAvailable(true)
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(seats);
    }

    // --- Фильмы ---
    @PostMapping("/movies")
    public ResponseEntity<MovieResponse> createMovie(@Valid @RequestBody MovieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movieService.createMovie(request));
    }

    @PutMapping("/movies/{id}")
    public ResponseEntity<MovieResponse> updateMovie(@PathVariable Long id, @Valid @RequestBody MovieRequest request) {
        return ResponseEntity.ok(movieService.updateMovie(id, request));
    }

    @DeleteMapping("/movies/{id}")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }

    // --- Сеансы ---
    @PostMapping("/sessions")
    public ResponseEntity<SessionResponse> createSession(@Valid @RequestBody SessionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sessionService.createSession(request));
    }

    @PutMapping("/sessions/{id}")
    public ResponseEntity<SessionResponse> updateSession(
            @PathVariable Long id,
            @Valid @RequestBody SessionRequest request) {
        return ResponseEntity.ok(sessionService.updateSession(id, request));
    }

    @DeleteMapping("/sessions/{id}")
    public ResponseEntity<Void> deleteSession(@PathVariable Long id) {
        sessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }
}