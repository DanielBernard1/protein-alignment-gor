import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.HashMap;

public class TrainGor4 {

    char[] aa = {'A','C','D','E','F','G','H','I','K','L','M','N','P','Q','R','S','T','V','W','Y'};

    int size = 17;

    static int aaIndex(char aa) {
        switch (aa) {
            case 'A': return 0;  case 'C': return 1;  case 'D': return 2;  case 'E': return 3;
            case 'F': return 4;  case 'G': return 5;  case 'H': return 6;  case 'I': return 7;
            case 'K': return 8;  case 'L': return 9;  case 'M': return 10; case 'N': return 11;
            case 'P': return 12; case 'Q': return 13; case 'R': return 14; case 'S': return 15;
            case 'T': return 16; case 'V': return 17; case 'W': return 18; case 'Y': return 19;
            default: return -1;
        }
    }

    public Model train(List<entry> data) {

        int half = size / 2;
        Model model = new Model(size);


        HashMap<String, Integer> Hmatrizen = new HashMap<>();
        HashMap<String, Integer> Ematrizen = new HashMap<>();
        HashMap<String, Integer> Cmatrizen = new HashMap<>();

        for (entry e : data) {
            for (int i = 0; i < e.seq.length; i++) {

                int centerIdx = aaIndex(e.seq[i]);
                if (centerIdx < 0) continue;


                if (e.ss[i] == 'H') {
                    for (int b = -half; b <= half; b++) {


                        if (i < half || i + half >= e.seq.length) continue;

                        int a1Idx = aaIndex(e.seq[i + b]);
                        if (a1Idx < 0) continue;


                        String name = "H," + e.seq[i] + "," + e.seq[i + b] + "," + b;


                        Integer value = Hmatrizen.get(name);

                        if (value == null) {
                            for (char a2 : aa) {
                                String n = "H," + e.seq[i] + "," + a2 + "," + b;
                                if (Hmatrizen.get(n) == null) {
                                    Hmatrizen.put(n, model.addMatrix(n));
                                }
                            }
                            value = Hmatrizen.get(name);
                        }


                        int[][] M = model.getMatrix(value);

                        for (int b2 = -half; b2 <= half; b2++) {
                            if (b2 <= b) continue;

                            int row = aaIndex(e.seq[i + b2]);
                            if (row < 0) continue;

                            M[row][b2 + half]++;
                        }
                    }
                }


                if (e.ss[i] == 'E') {
                    for (int b = -half; b <= half; b++) {

                        if (i < half || i + half >= e.seq.length) continue;

                        int a1Idx = aaIndex(e.seq[i + b]);
                        if (a1Idx < 0) continue;


                        String name = "E," + e.seq[i] + "," + e.seq[i + b] + "," + b;


                        Integer value = Ematrizen.get(name);

                        if (value == null) {
                            for (char a2 : aa) {
                                String n = "E," + e.seq[i] + "," + a2 + "," + b;
                                if (Ematrizen.get(n) == null) {
                                    Ematrizen.put(n, model.addMatrix(n));
                                }
                            }
                            value = Ematrizen.get(name);
                        }


                        int[][] M = model.getMatrix(value);

                        for (int b2 = -half; b2 <= half; b2++) {
                            if (b2 <= b) continue;

                            int row = aaIndex(e.seq[i + b2]);
                            if (row < 0) continue;

                            M[row][b2 + half]++;
                        }
                    }
                }


                if (e.ss[i] == 'C') {
                    for (int b = -half; b <= half; b++) {

                        if (i < half || i + half >= e.seq.length) continue;

                        int a1Idx = aaIndex(e.seq[i + b]);
                        if (a1Idx < 0) continue;


                        String name = "C," + e.seq[i] + "," + e.seq[i + b] + "," + b;


                        Integer value = Cmatrizen.get(name);

                        if (value == null) {
                            for (char a2 : aa) {
                                String n = "C," + e.seq[i] + "," + a2 + "," + b;
                                if (Cmatrizen.get(n) == null) {
                                    Cmatrizen.put(n, model.addMatrix(n));
                                }
                            }
                            value = Cmatrizen.get(name);
                        }


                        int[][] M = model.getMatrix(value);

                        for (int b2 = -half; b2 <= half; b2++) {
                            if (b2 <= b) continue;

                            int row = aaIndex(e.seq[i + b2]);
                            if (row < 0) continue;

                            M[row][b2 + half]++;
                        }
                    }
                }
            }
        }

        return model;
    }
}