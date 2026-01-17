package software.ulpgc.Kata6.architecture.view;

import software.ulpgc.Kata6.architecture.io.Store;
import software.ulpgc.Kata6.architecture.model.Movie;

import java.util.stream.Stream;

public class Query {
    private final Store store;

    private Query(Store store) {
        this.store = store;
    }

    public static Query with(Store store) {
        return new Query(store);
    }

    public Stream<Movie> betweenYear(int from, int to) {
        return store.movies()
                .filter(movie -> movie.year() >=from)
                .filter(movie -> movie.year() <=to);
    }
}
