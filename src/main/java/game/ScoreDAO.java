package game;

import javax.sql.DataSource;
import java.sql.*;
import java.util.*;
import org.springframework.stereotype.Repository;

@Repository
class ScoreDAO {
    private final DataSource db;
    ScoreDAO(DataSource db) { this.db = db; }

    void save(String player, int score) throws SQLException {
        String sql = "INSERT INTO game_scores(player_name,score,difficulty) VALUES(?,?,'NORMAL')";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, player);
            ps.setInt(2, score);
            ps.executeUpdate();
        }
    }

    record Entry(String name, int score, String difficulty, String time) {}

    List<Entry> top() throws SQLException {
        var rows = new ArrayList<Entry>();
        String sql = "SELECT * FROM game_scores ORDER BY score DESC, played_at ASC, id ASC LIMIT 10";
        try (Connection c = db.getConnection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new Entry(rs.getString("player_name"), rs.getInt("score"),
                        rs.getString("difficulty"), rs.getTimestamp("played_at").toString().substring(0,19)));
            }
        }
        return rows;
    }
}
