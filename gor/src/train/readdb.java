import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class readdb {



    int size = 17;
    List<entry> data  = new ArrayList<>();


    public List<entry> read(String input) {
        data.clear();
        String line;

        try {
            BufferedReader br = new BufferedReader(new FileReader(input));
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                if (line.startsWith(">")) {
                    String header = line.substring(1).trim();

                    String seqLine = br.readLine();
                    String ssLine = br.readLine();

                    if (seqLine == null || ssLine == null) break;

                    char[] seq = seqLine.substring(2).trim().toCharArray();
                    char[] ss  = ssLine.substring(2).trim().toCharArray();

                    entry a = new entry(header, seq, ss);
                    data.add(a);
                }
            }
        } catch (IOException e) {
            System.out.println(e);
        }
        return data;
    }

}





