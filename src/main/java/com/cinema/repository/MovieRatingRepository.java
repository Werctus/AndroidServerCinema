package com.cinema.repository;

import com.cinema.entity.MovieRating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MovieRatingRepository extends JpaRepository<MovieRating, Long> {
    Optional<MovieRating> findByUserIdAndMovieId(Long userId, Long movieId);

    @Query("SELECT AVG(r.score) FROM MovieRating r WHERE r.movie.id = :movieId")
    Double findAverageScoreByMovieId(@Param("movieId") Long movieId);

    long countByMovieId(Long movieId);

    @Modifying
    @Query("DELETE FROM MovieRating r WHERE r.user.id = :userId")
    void deleteAllByUserId(@Param("userId") Long userId);
}
