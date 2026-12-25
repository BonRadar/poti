package si.bonradar.poti.services.lpp;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.zip.ZipFile;

/** Branje ene datoteke CSV iz arhiva GTFS, vrstico za vrstico. */
final class CsvTable {

    private CsvTable() {
    }

    /** Za vsako vrstico pokliče {@code rowConsumer}; ta dobi funkcijo "ime stolpca → vrednost". */
    static void read(ZipFile zip, String fileName, Consumer<Function<String, String>> rowConsumer)
            throws IOException {
        var entry = zip.getEntry(fileName);
        if (entry == null) {
            throw new IOException("V arhivu GTFS manjka " + fileName);
        }
        try (var reader = new BufferedReader(
                new InputStreamReader(zip.getInputStream(entry), StandardCharsets.UTF_8))) {
            var header = split(reader.readLine().replace("\uFEFF", ""));
            var columns = new HashMap<String, Integer>();
            for (int i = 0; i < header.size(); i++) {
                columns.put(header.get(i), i);
            }
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    var values = split(line);
                    rowConsumer.accept(column -> values.get(columns.get(column)));
                }
            }
        }
    }

    /** Razdeli vrstico po vejicah; vejica znotraj narekovajev je del vrednosti. */
    static List<String> split(String line) {
        var values = new ArrayList<String>();
        var value = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                // dva zaporedna narekovaja znotraj narekovajev pomenita en narekovaj
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    value.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(value.toString());
                value.setLength(0);
            } else {
                value.append(c);
            }
        }
        values.add(value.toString());
        return values;
    }
}
