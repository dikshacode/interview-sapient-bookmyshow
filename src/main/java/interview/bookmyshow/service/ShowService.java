package interview.bookmyshow.service;

import interview.bookmyshow.models.ShowDTO;
import java.time.LocalDate;
import java.util.List;

public interface ShowService {
    List<ShowDTO> findShowsByMovieAndCity(Long movieId, Long cityId, LocalDate date);
    List<ShowDTO> findShowsByCity(Long cityId, LocalDate date);
}
