package game;

import jakarta.servlet.http.HttpSession;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.sql.SQLException;
import java.util.*;
import static org.springframework.http.HttpStatus.*;

@SpringBootApplication
@RestController
public class MathWhiz {
    public static void main(String[] args) {
        SpringApplication.run(MathWhiz.class, args);
    }

    private final ScoreDAO scores;
    MathWhiz(ScoreDAO scores) { this.scores = scores; }

    @PostMapping("/start")
    Round start(@RequestParam String name, HttpSession session) {
        if (name.isBlank() || name.length() > 100) throw new ResponseStatusException(BAD_REQUEST);
        Round round = Round.generate(name.strip());
        session.setAttribute("round", round);
        return round;
    }

    record Submission(UUID id, List<String> answers) {}

    @PostMapping("/submit")
    Round.Result submit(@RequestBody Submission input, HttpSession session) throws SQLException {
        Round round = (Round) session.getAttribute("round");
        if (round == null || !round.id().equals(input.id())) throw new ResponseStatusException(CONFLICT);
        synchronized (round) {
            if (session.getAttribute("round") != round) throw new ResponseStatusException(CONFLICT);
            try {
                var result = round.grade(input.answers());
                scores.save(round.name(), result.score());
                session.removeAttribute("round");
                return result;
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(BAD_REQUEST);
            }
        }
    }

    @GetMapping("/scores")
    List<ScoreDAO.Entry> scores() throws SQLException { return scores.top(); }
}
