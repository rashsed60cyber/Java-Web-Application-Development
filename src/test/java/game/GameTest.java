package game;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.*;
import static game.MathService.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties="spring.datasource.url=jdbc:h2:mem:test")
class GameTest {
    @Test void integers() {
        assertEquals(1, isPrime(7));
        for (int n : new int[]{8,1,0,-3}) assertEquals(0, isPrime(n));
        assertEquals(2, calculateMod(17,5));
        assertEquals(-2, calculateMod(-17,5));
        assertEquals(2, calculateMod(17,-5));
        assertThrows(IllegalArgumentException.class, () -> calculateMod(7,0));
    }

    @Test void angles() {
        assertEquals(.5, calculateSin(30), 1e-9);
        assertEquals(.5, calculateCos(60), 1e-9);
        assertEquals(1, calculateTan(45), 1e-9);
        assertThrows(IllegalArgumentException.class, () -> calculateTan(-270));
    }

    @Test void scoring() {
        var r = new Round("Test", UUID.randomUUID(), 7,17,5,
                new Round.Trig("sin",30), new Round.Trig("tan",45));
        assertEquals(10,r.grade(List.of("1","2",".5005","1")).score());
        assertEquals(0,r.grade(List.of("0","1","0","0")).score());
        assertEquals(5,r.grade(List.of("0","2","0","1")).score());
        assertThrows(IllegalArgumentException.class, () -> r.grade(List.of("1","2.1","0","1")));
    }

    @Autowired ScoreDAO dao;
    @Test void leaderboard() throws Exception {
        for (int i=0; i<=10; i++) dao.save("Player "+i,i);
        dao.save("Second",10);
        var rows = dao.top();
        assertEquals(10,rows.size());
        assertEquals("Player 10",rows.get(0).name());
        assertEquals("Second",rows.get(1).name());
        assertEquals(2,rows.get(9).score());
    }
}
