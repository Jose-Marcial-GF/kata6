package software.ulpgc.Kata6.app.rosemary;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.Kata6.app.cilantro.DatabaseStore;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Main {

    private final DatabaseStore databaseStore;

    public Main(Connection connection) throws SQLException {
        this.databaseStore = new DatabaseStore(connection);
        databaseStore.addQuery("getBetweenYears", "year BETWEEN ? AND ?");
        databaseStore.addQuery("getLonger", "duration >= ?");
    }

    static void main() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:movies.db");
        Main main = new Main(connection);
        Javalin javalin = Javalin.create();
        javalin.start(8080);
        javalin.get("movies/year", main::getMoviesBetweenYears);
        javalin.get("movies/duration", main::getMoviesLonger);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> close(connection)));
    }

    private void getMoviesLonger(Context context) {
        try {
            String time = context.queryParam("time");
            context.json(databaseStore.applyQuery("getLonger", time).toList());
        } catch (SQLException e) {
            context.status(400);
            context.result("check the time values");
        }

    }

    private void getMoviesBetweenYears(Context context) {
        try {
            String from = context.queryParam("from");
            String to = context.queryParam("to");
            context.json(databaseStore.applyQuery("getBetweenYears", from, to).toList());
        } catch (Exception e) {
            context.status(400);
            context.result("check the from and to values");
        }
    }

    private static void close(Connection connection) {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
