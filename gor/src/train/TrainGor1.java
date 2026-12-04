import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class TrainGor1 {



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
        int C = model.addMatrix("C");
        int E = model.addMatrix("E");
        int H = model.addMatrix("H");


        for (entry e : data) {
            for (int i = 0; i < e.seq.length; i++) {
                if (e.ss[i] == 'H') {
                    for (int b = -half; b <= half; b++) {
                        if (i >= half && i + half < e.seq.length)  {

                            if (aaIndex(e.seq[i+b]) >= 0) {
                                model.getMatrix(H)[aaIndex(e.seq[i+b])][b+half] += 1;}
                        }
                    }
                }
                if (e.ss[i] == 'E') {
                    for (int b = -half; b <= half; b++) {
                        if (i >= half && i + half < e.seq.length) {
                            if (aaIndex(e.seq[i+b]) >= 0) {
                                model.getMatrix(E)[aaIndex(e.seq[i+b])][b + half] += 1;}

                        }
                    }
                }

                if (e.ss[i] == 'C') {
                    for (int b = -half; b <= half; b++) {
                        if (i >= half && i + half < e.seq.length) {
                            if (aaIndex(e.seq[i+b]) >= 0) {
                                model.getMatrix(C)[aaIndex(e.seq[i+b])][b+half] += 1;}

                        }
                    }
                }

            }

        }
        return model;
    }
}




