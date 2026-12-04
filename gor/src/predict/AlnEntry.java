import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class AlnEntry {

    public static class Entry {
        public String id;
        public String as;
        public String[] homologs;

        public Entry(String id, String as, ArrayList<String> homologList) {
            this.id = id;
            this.as = as;
            this.homologs = homologList.toArray(new String[0]);
        }
    }

    protected static ArrayList<Entry> alnReader(File folder) {
        ArrayList<Entry> entries = new ArrayList<>();



        for (File file : folder.listFiles()) {
            if (!file.getName().endsWith(".aln")) continue;
            String id = null;
            String as = null;
            ArrayList<String> homologs = new ArrayList<>();

            try (Scanner sc = new Scanner(file)) {
                while (sc.hasNextLine()) {
                    String line = sc.nextLine().trim();
                    if (line.startsWith(">")) {
                        id = line.substring(1).trim();
                    } else if (line.startsWith("AS ")) {
                        as = line.substring(3);
                    } else if (Character.isDigit(line.charAt(0))) {
                        homologs.add(line.split(" ")[1]);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error reading file");
            }

            entries.add(new Entry(id, as, homologs));
        }
        return entries;
    }
}


