package software.ulpgc.Kata6.app.cilantro;

import software.ulpgc.Kata6.app.Desktop;
import software.ulpgc.Kata6.app.MovieDeserializer;
import software.ulpgc.Kata6.app.parsley.RemoteStore;
import software.ulpgc.Kata6.architecture.io.Store;
import software.ulpgc.Kata6.architecture.model.Movie;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.stream.Stream;

public class Main {

    private static final String database = "movies.db";

    static void main() throws SQLException {
        try (Connection connection = DriverManager.getConnection("jdbc:sqlite:" + database)) {
        
            connection.setAutoCommit(false);
            Desktop.with(moviesIn(connection))
                    .display()
                    .setVisible(true);
        }
    }

    private static Store moviesIn(Connection connection) throws SQLException {
        if(isDatabaseEmpty()) insertMoviesIn(connection);

        return new DatabaseStore(connection);
    }

    private static void insertMoviesIn(Connection connection) throws SQLException {
        Stream<Movie> movies = new RemoteStore(MovieDeserializer::fromTsv).movies();
        new DatabaseRecorder(connection).record(movies);
    }

    private static boolean isDatabaseEmpty() {
        return new File(database).length() == 0;
    }
}
