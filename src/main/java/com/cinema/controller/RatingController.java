package com.cinema.controller;

import com.cinema.dto.request.RatingRequest;
import com.cinema.dto.response.RatingResponse;
import com.cinema.entity.Movie;
import com.cinema.entity.MovieRating;
import com.cinema.entity.User;
import com.cinema.exception.BusinessLogicException;
import com.cinema.repository.MovieRatingRepository;
import com.cinema.repository.MovieRepository;
import com.cinema.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/movies/{movieId}/rating")
@RequiredArgsConstructor
public class RatingController {

    private final MovieRatingRepository ratingRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;

    @GetMapping("/my")
    public ResponseEntity<RatingResponse> getMyRating(
            @PathVariable Long movieId,
            Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessLogicException("Пользователь не найден"));

        Integer userScore = ratingRepository.findByUserIdAndMovieId(user.getId(), movieId)
                .map(MovieRating::getScore)
                .orElse(null);

        return ResponseEntity.ok(buildRatingResponse(movieId, userScore));
    }

    @PostMapping
    @Transactional
    public ResponseEntity<RatingResponse> rateMovie(
            @PathVariable Long movieId,
            @Valid @RequestBody RatingRequest request,
            Authentication authentication) {
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BusinessLogicException("Пользователь не найден"));

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new BusinessLogicException("Фильм не найден"));

        MovieRating rating = ratingRepository.findByUserIdAndMovieId(user.getId(), movieId)
                .orElseGet(() -> MovieRating.builder().user(user).movie(movie).build());

        rating.setScore(request.getScore());
        rating.setUpdatedAt(LocalDateTime.now());
        ratingRepository.save(rating);

        return ResponseEntity.ok(buildRatingResponse(movieId, rating.getScore()));
    }

    private RatingResponse buildRatingResponse(Long movieId, Integer userScore) {
        Double avg = ratingRepository.findAverageScoreByMovieId(movieId);
        long count = ratingRepository.countByMovieId(movieId);
        Double rounded = avg != null ? Math.round(avg * 10.0) / 10.0 : null;
        return RatingResponse.builder()
                .averageRating(rounded)
                .ratingCount(count)
                .userScore(userScore)
                .build();
    }
}
