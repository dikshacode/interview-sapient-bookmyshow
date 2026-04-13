package interview.bookmyshow.controller;

import interview.bookmyshow.models.ShowDTO;
import interview.bookmyshow.service.ShowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService service;

    public ShowController(ShowService service) {
        this.service = service;
    }

    @GetMapping("/movie/{movieId}/city/{cityId}")
    public ResponseEntity<List<ShowDTO>> getShowsByMovieAndCity(
            @PathVariable Long movieId,
            @PathVariable Long cityId,
            @RequestParam LocalDate date) {
        List<ShowDTO> shows = service.findShowsByMovieAndCity(movieId, cityId, date);
        return ResponseEntity.ok(shows);
    }

    @GetMapping("/city/{cityId}")
    public ResponseEntity<List<ShowDTO>> getShowsByCity(
            @PathVariable Long cityId,
            @RequestParam LocalDate date) {
        List<ShowDTO> shows = service.findShowsByCity(cityId, date);
        return ResponseEntity.ok(shows);
    }
}
