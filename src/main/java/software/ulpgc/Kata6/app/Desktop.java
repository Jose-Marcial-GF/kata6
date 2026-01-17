package software.ulpgc.Kata6.app;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import software.ulpgc.Kata6.architecture.io.Store;
import software.ulpgc.Kata6.architecture.view.Query;
import software.ulpgc.Kata6.architecture.viewmodel.Histogram;
import software.ulpgc.Kata6.architecture.model.Movie;
import software.ulpgc.Kata6.architecture.tasks.HistogramBuilder;

import javax.swing.*;
import java.awt.*;
import java.util.stream.Stream;


public class Desktop extends JFrame {

    private final Store store;

    private Desktop(Store store){
        this.store = store;
        this.setTitle("histogram display");
        this.setSize(800, 800);
        this.setResizable(false);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    public static Desktop with(Store store){
        return new Desktop(store);
    }

    public Desktop display() {
        display(histogramOf(movies()));
        return this;
    }

    private static Histogram histogramOf(Stream<Movie> movies) {
        return HistogramBuilder.with(movies)
                .title("histogram of years")
                .x("years")
                .legend("movie count")
                .build(Movie::year);
    }

    private Stream<Movie> movies() {
        return Query.with(store).betweenYear(1990, 2025);
        }

    private void display(Histogram histogram) {
        this.getContentPane().add(displayOf(histogram));
    }

    private Component displayOf(Histogram histogram) {
        return new ChartPanel(chartOf(histogram));
    }

    private JFreeChart chartOf(Histogram histogram) {
        return ChartFactory.createHistogram(
                histogram.title(),
                histogram.x(),
                "count",
                datasetOf(histogram)
        );
    }

    private XYSeriesCollection datasetOf(Histogram histogram) {
        XYSeriesCollection collection = new XYSeriesCollection();
        collection.addSeries(seriesOf(histogram));
        return collection;
    }

    private XYSeries seriesOf(Histogram histogram) {
        XYSeries xySeries = new XYSeries(histogram.legend());
        for (Integer year : histogram) {
            xySeries.add(year, histogram.count(year));
        }
        return xySeries;
    }
}