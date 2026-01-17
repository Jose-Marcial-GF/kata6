package software.ulpgc.Kata6.app.cilantro;

import software.ulpgc.Kata6.architecture.io.Store;
import software.ulpgc.Kata6.architecture.model.Movie;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

public class DatabaseStore implements Store {

    private final Connection connection;
    private final Map<String, PreparedStatement> querys;
    private final String SELECT = "SELECT * FROM movies";
    private int i;

    public DatabaseStore(Connection connection) {
        this.connection = connection;
        this.querys = new HashMap<>();
    }

    public DatabaseStore addQuery(String condition, String SQLsyntax) throws SQLException {
        querys.put(condition, toPrepareStatement(SQLsyntax));
        return this;
    }

    private PreparedStatement toPrepareStatement(String sqLsyntax) throws SQLException {
        return connection.prepareStatement(SELECT + " WHERE " + sqLsyntax);
    }

    public Stream<Movie> applyQuery(String condition, String... values) throws SQLException {
        return moviesIn(resultSetWith(querys.get(condition), values));
    }

    private ResultSet resultSetWith(PreparedStatement preparedStatement, String[] values) throws SQLException {
        this.i = 0;
        Arrays.stream(values).forEach(value -> insertInto(preparedStatement, value));
        return preparedStatement.executeQuery();
    }

    private void insertInto(PreparedStatement preparedStatement, String value) {
        try {
            preparedStatement.setObject(++i, value);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Stream<Movie> movies() {
        try {
            return moviesIn(resultSet());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Stream<Movie> moviesIn(ResultSet resultSet) {
        return Stream.generate(() -> nextMovieIn(resultSet))
                .onClose(() -> close(resultSet))
                .takeWhile(Objects::nonNull);
    }

    private void close(ResultSet resultSet) {
        try {
            resultSet.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Movie nextMovieIn(ResultSet resultSet) {
        try {
            return resultSet.next() ? reaMovieFrom(resultSet) : null;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private Movie reaMovieFrom(ResultSet resultSet) throws SQLException {
        return new Movie(resultSet.getString(1),
                resultSet.getInt(2),
                resultSet.getInt(3)
                );
    }

    private ResultSet resultSet() throws SQLException {
        return connection.createStatement().executeQuery(SELECT);
    }
}
