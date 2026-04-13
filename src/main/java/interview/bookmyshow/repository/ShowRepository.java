package interview.bookmyshow.repository;

import interview.bookmyshow.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {
    
    @Query("SELECT s FROM Show s " +
           "JOIN s.theatre t " +
           "JOIN s.movie m " +
           "WHERE m.id = :movieId " +
           "AND t.city.id = :cityId " +
           "AND s.showDate = :date")
    List<Show> findShowsByMovieAndCityAndDate(
            @Param("movieId") Long movieId,
            @Param("cityId") Long cityId,
            @Param("date") LocalDate date
    );

    @Query("SELECT s FROM Show s " +
           "JOIN s.theatre t " +
           "WHERE t.city.id = :cityId " +
           "AND s.showDate = :date")
    List<Show> findShowsByCityAndDate(
            @Param("cityId") Long cityId,
            @Param("date") LocalDate date
    );
}
