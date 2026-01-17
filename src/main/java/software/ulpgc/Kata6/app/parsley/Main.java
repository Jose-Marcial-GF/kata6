package software.ulpgc.Kata6.app.parsley;

import software.ulpgc.Kata6.app.Desktop;
import software.ulpgc.Kata6.app.MovieDeserializer;

public class Main {
    static void main() {
        Desktop.with( new RemoteStore(MovieDeserializer::fromTsv)).display()
                .setVisible(true);
    }
}