package com.cinema.controller;

import com.cinema.dto.request.CinemaRequest;
import com.cinema.dto.request.HallRequest;
import com.cinema.dto.response.CinemaResponse;
import com.cinema.dto.response.GenreResponse;
import com.cinema.dto.response.HallResponse;
import com.cinema.dto.response.UserResponse;
import com.cinema.entity.Cinema;
import com.cinema.entity.Genre;
import com.cinema.entity.Hall;
import com.cinema.entity.Seat;
import com.cinema.entity.User;
import com.cinema.entity.UserRole;
import com.cinema.exception.BusinessLogicException;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.CinemaRepository;
import com.cinema.repository.GenreRepository;
import com.cinema.repository.HallRepository;
import com.cinema.repository.MovieRatingRepository;
import com.cinema.repository.RefreshTokenRepository;
import com.cinema.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final GenreRepository genreRepository;
    private final HallRepository hallRepository;
    private final CinemaRepository cinemaRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final MovieRatingRepository movieRatingRepository;
    private final BookingRepository bookingRepository;

    // --- Справочник кинотеатров ---

    @GetMapping("/cinemas")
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

    @PostMapping("/cinemas")
    public ResponseEntity<CinemaResponse> createCinema(@Valid @RequestBody CinemaRequest request) {
        Cinema cinema = Cinema.builder()
                .name(request.getName().trim())
                .address(request.getAddress().trim())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .phone(request.getPhone())
                .build();
        Cinema saved = cinemaRepository.save(cinema);
        return ResponseEntity.status(HttpStatus.CREATED).body(CinemaResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .address(saved.getAddress())
                .latitude(saved.getLatitude())
                .longitude(saved.getLongitude())
                .phone(saved.getPhone())
                .build());
    }

    @PutMapping("/cinemas/{id}")
    public ResponseEntity<CinemaResponse> updateCinema(
            @PathVariable Long id,
            @Valid @RequestBody CinemaRequest request) {
        Cinema cinema = cinemaRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException("Кинотеатр не найден"));
        cinema.setName(request.getName().trim());
        cinema.setAddress(request.getAddress().trim());
        cinema.setLatitude(request.getLatitude());
        cinema.setLongitude(request.getLongitude());
        cinema.setPhone(request.getPhone());

        Cinema saved = cinemaRepository.save(cinema);
        return ResponseEntity.ok(CinemaResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .address(saved.getAddress())
                .latitude(saved.getLatitude())
                .longitude(saved.getLongitude())
                .phone(saved.getPhone())
                .build());
    }

    @DeleteMapping("/cinemas/{id}")
    public ResponseEntity<Void> deleteCinema(@PathVariable Long id) {
        if (!cinemaRepository.existsById(id)) {
            throw new BusinessLogicException("Кинотеатр не найден");
        }
        cinemaRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- Управление пользователями ---

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(u -> UserResponse.builder()
                        .id(u.getId())
                        .email(u.getEmail())
                        .firstName(u.getFirstName())
                        .lastName(u.getLastName())
                        .role(u.getRole())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}/role")
    @Transactional
    public ResponseEntity<UserResponse> changeUserRole(
            @PathVariable Long id,
            @RequestParam UserRole role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException("Пользователь не найден"));

        if (user.getRole() == UserRole.ADMIN && role != UserRole.ADMIN
                && userRepository.findByRole(UserRole.ADMIN).size() <= 1) {
            throw new BusinessLogicException("Нельзя снять роль с единственного администратора системы");
        }

        user.setRole(role);
        userRepository.save(user);

        return ResponseEntity.ok(UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .build());
    }

    @DeleteMapping("/users/{id}")
    @Transactional
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException("Пользователь не найден"));

        if (user.getRole() == UserRole.ADMIN && userRepository.findByRole(UserRole.ADMIN).size() <= 1) {
            throw new BusinessLogicException("Нельзя удалить единственного администратора системы");
        }

        if (!bookingRepository.findByUserIdOrderByCreatedAtDesc(id).isEmpty()) {
            throw new BusinessLogicException("Нельзя удалить пользователя, у которого есть бронирования");
        }

        refreshTokenRepository.deleteAllByUserId(id);
        movieRatingRepository.deleteAllByUserId(id);
        userRepository.delete(user);
        return ResponseEntity.noContent().build();
    }

    // --- Справочник жанров ---

    @PostMapping("/genres")
    public ResponseEntity<GenreResponse> createGenre(@RequestParam String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessLogicException("Название жанра обязательно");
        }
        Genre genre = new Genre(name.trim());
        Genre saved = genreRepository.save(genre);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new GenreResponse(saved.getId(), saved.getName()));
    }

    @DeleteMapping("/genres/{id}")
    public ResponseEntity<Void> deleteGenre(@PathVariable Long id) {
        if (!genreRepository.existsById(id)) {
            throw new BusinessLogicException("Жанр не найден");
        }
        genreRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- Справочник залов и генерация мест ---

    @GetMapping("/halls")
    public ResponseEntity<List<HallResponse>> getAllHalls() {
        List<HallResponse> halls = hallRepository.findAll().stream()
                .map(this::mapHallToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(halls);
    }

    @PostMapping("/halls")
    @Transactional
    public ResponseEntity<HallResponse> createHall(@Valid @RequestBody HallRequest request) {
        if (hallRepository.findByName(request.getName()).isPresent()) {
            throw new BusinessLogicException("Зал с таким названием уже существует");
        }

        Hall hall = new Hall(request.getName(), 0);
        hall.setDescription(request.getDescription());
        hall.setIsActive(true);
        if (request.getCinemaId() != null) {
            Cinema cinema = cinemaRepository.findById(request.getCinemaId())
                    .orElseThrow(() -> new BusinessLogicException("Кинотеатр не найден"));
            hall.setCinema(cinema);
        }

        List<Seat> seats = new ArrayList<>();
        if (request.getSeats() != null && !request.getSeats().isEmpty()) {
            for (HallRequest.SeatConfig sc : request.getSeats()) {
                if ("EMPTY".equalsIgnoreCase(sc.getSeatType())) {
                    continue;
                }
                Seat seat = new Seat(hall, sc.getRowNumber(), sc.getSeatNumber());
                seat.setSeatType("VIP".equalsIgnoreCase(sc.getSeatType()) ? "VIP" : "STANDARD");
                seats.add(seat);
            }
        } else {
            Set<Integer> vipRows = request.getVipRows() != null ? request.getVipRows() : Set.of();
            for (int row = 1; row <= request.getRowsCount(); row++) {
                String seatType = vipRows.contains(row) ? "VIP" : "STANDARD";
                for (int seatNum = 1; seatNum <= request.getSeatsPerRow(); seatNum++) {
                    Seat seat = new Seat(hall, row, seatNum);
                    seat.setSeatType(seatType);
                    seats.add(seat);
                }
            }
        }

        if (seats.isEmpty()) {
            throw new BusinessLogicException("В зале должно быть хотя бы одно посадочное место");
        }

        hall.setCapacity(seats.size());
        hall.setSeats(seats);

        Hall saved = hallRepository.save(hall);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapHallToResponse(saved));
    }

    @PutMapping("/halls/{id}")
    @Transactional
    public ResponseEntity<HallResponse> updateHall(
            @PathVariable Long id,
            @Valid @RequestBody HallRequest request) {
        Hall hall = hallRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException("Зал не найден"));

        hallRepository.findByName(request.getName())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BusinessLogicException("Зал с таким названием уже существует");
                });

        hall.setName(request.getName());
        hall.setDescription(request.getDescription());
        if (request.getCinemaId() != null) {
            Cinema cinema = cinemaRepository.findById(request.getCinemaId())
                    .orElseThrow(() -> new BusinessLogicException("Кинотеатр не найден"));
            hall.setCinema(cinema);
        } else {
            hall.setCinema(null);
        }

        if (request.getSeats() != null && !request.getSeats().isEmpty()) {
            List<Seat> existingSeats = hall.getSeats();
            List<Seat> updatedSeats = new ArrayList<>();

            for (HallRequest.SeatConfig sc : request.getSeats()) {
                if ("EMPTY".equalsIgnoreCase(sc.getSeatType())) {
                    continue;
                }
                String targetType = "VIP".equalsIgnoreCase(sc.getSeatType()) ? "VIP" : "STANDARD";
                Seat existing = existingSeats.stream()
                        .filter(s -> s.getRowNumber().equals(sc.getRowNumber())
                                && s.getSeatNumber().equals(sc.getSeatNumber()))
                        .findFirst()
                        .orElse(null);

                if (existing != null) {
                    existing.setSeatType(targetType);
                    updatedSeats.add(existing);
                } else {
                    Seat newSeat = new Seat(hall, sc.getRowNumber(), sc.getSeatNumber());
                    newSeat.setSeatType(targetType);
                    updatedSeats.add(newSeat);
                }
            }

            if (updatedSeats.isEmpty()) {
                throw new BusinessLogicException("В зале должно быть хотя бы одно посадочное место");
            }

            existingSeats.clear();
            existingSeats.addAll(updatedSeats);
            hall.setCapacity(updatedSeats.size());
        }

        return ResponseEntity.ok(mapHallToResponse(hallRepository.save(hall)));
    }

    @PutMapping("/halls/{id}/toggle")
    public ResponseEntity<HallResponse> toggleHallStatus(@PathVariable Long id) {
        Hall hall = hallRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException("Зал не найден"));
        hall.setIsActive(!Boolean.TRUE.equals(hall.getIsActive()));
        return ResponseEntity.ok(mapHallToResponse(hallRepository.save(hall)));
    }

    @DeleteMapping("/halls/{id}")
    public ResponseEntity<Void> deleteHall(@PathVariable Long id) {
        Hall hall = hallRepository.findById(id)
                .orElseThrow(() -> new BusinessLogicException("Зал не найден"));
        hall.setIsActive(false);
        hallRepository.save(hall);
        return ResponseEntity.noContent().build();
    }

    private HallResponse mapHallToResponse(Hall hall) {
        return HallResponse.builder()
                .id(hall.getId())
                .name(hall.getName())
                .capacity(hall.getCapacity())
                .description(hall.getDescription())
                .isActive(hall.getIsActive())
                .cinemaId(hall.getCinema() != null ? hall.getCinema().getId() : null)
                .cinemaName(hall.getCinema() != null ? hall.getCinema().getName() : null)
                .build();
    }
}
