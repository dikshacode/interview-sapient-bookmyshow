package interview.bookmyshow.service.impl;

import interview.bookmyshow.entity.Show;
import interview.bookmyshow.models.ShowDTO;
import interview.bookmyshow.repository.ShowRepository;
import interview.bookmyshow.service.ShowService;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShowServiceImpl implements ShowService {

    private static final Logger logger = LoggerFactory.getLogger(ShowServiceImpl.class);
    private final ShowRepository repository;

    public ShowServiceImpl(ShowRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<ShowDTO> findShowsByMovieAndCity(Long movieId, Long cityId, LocalDate date) {
        logger.info("Searching shows for movieId: {}, cityId: {}, date: {}", movieId, cityId, date);
        List<Show> shows = repository.findShowsByMovieAndCityAndDate(movieId, cityId, date);
        logger.debug("Found {} shows", shows.size());
        return shows.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<ShowDTO> findShowsByCity(Long cityId, LocalDate date) {
        logger.info("Searching shows for cityId: {}, date: {}", cityId, date);
        List<Show> shows = repository.findShowsByCityAndDate(cityId, date);
        logger.debug("Found {} shows", shows.size());
        return shows.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private ShowDTO toDTO(Show show) {
        return new ShowDTO(
                show.getId(),
                show.getTheatre().getName(),
                show.getMovie().getTitle(),
                show.getShowDate(),
                show.getStartTime(),
                show.getEndTime(),
                show.getTicketPrice(),
                show.getAvailableSeats()
        );
    }
}
