import java.util.Comparator;

class GOR4vergleich implements Comparator<String> {
        @Override
        public int compare(String name, String name2) {
            int k = name.lastIndexOf(',');
            int e = name2.lastIndexOf(',');

            String pa = name.substring(0, k);
            String pb= name2.substring(0, e);

            int cmp = pa.compareTo(pb);
            if (cmp != 0) return cmp;

            int oa = Integer.parseInt(name.substring(k + 1));
            int ob = Integer.parseInt(name2.substring(e + 1));
            return Integer.compare(oa, ob);
        }
    }
