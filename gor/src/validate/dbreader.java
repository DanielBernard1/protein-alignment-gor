import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class dbreader {

    int size = 17;
    List<entry> data = new ArrayList<>();

    public List<entry> read(String input) {
        data.clear();
        List<String> lines = new ArrayList<>();

        // Datei komplett einlesen
        try (BufferedReader br = new BufferedReader(new FileReader(input))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.out.println(e);
            return data;
        }

        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i).trim();

            if (line.startsWith(">")) {
                String header = line.substring(1).trim();
                i++;

                // AS-Zeilen sammeln (erste Zeile beginnt mit "AS ", Folgezeilen haben kein Prefix)
                StringBuilder seqBuilder = new StringBuilder();
                if (i < lines.size() && lines.get(i).startsWith("AS ")) {
                    seqBuilder.append(lines.get(i).substring(3).trim());
                    i++;
                    while (i < lines.size()
                            && !lines.get(i).startsWith("SS ")
                            && !lines.get(i).startsWith(">")
                            && !lines.get(i).trim().isEmpty()) {
                        seqBuilder.append(lines.get(i).trim());
                        i++;
                    }
                }

                // SS-Zeilen sammeln (erste Zeile beginnt mit "SS ", Folgezeilen haben kein Prefix)
                StringBuilder ssBuilder = new StringBuilder();
                if (i < lines.size() && lines.get(i).startsWith("SS ")) {
                    ssBuilder.append(lines.get(i).substring(3).trim());
                    i++;
                    while (i < lines.size()
                            && !lines.get(i).startsWith(">")
                            && !lines.get(i).trim().isEmpty()) {
                        ssBuilder.append(lines.get(i).trim());
                        i++;
                    }
                }

                char[] seq = seqBuilder.toString().toCharArray();
                char[] ss = ssBuilder.toString().toCharArray();

                entry a = new entry(header, seq, ss);
                data.add(a);

            } else {
                i++;
            }
        }

        return data;
    }
}