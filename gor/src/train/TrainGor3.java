import java.util.List;
import java.util.Arrays;

public class TrainGor3 {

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


        int[] Hmatrizen = new int[aa.length];
        Arrays.fill(Hmatrizen, -1);
        int[] Ematrizen = new int[aa.length]; Arrays.fill(Ematrizen, -1);
        int[] Cmatrizen = new int[aa.length]; Arrays.fill(Cmatrizen, -1);

        for (entry e : data) {
            for (int i = 0; i < e.seq.length; i++) {

                if (e.ss[i] == 'H') {

                    for (int j = 0; j < aa.length; j++) {
                        if (e.seq[i] == aa[j]) {

                            int H = Hmatrizen[j];
                            if (H == -1) {
                                H = model.addMatrix(aa[j] + ",H" );
                                Hmatrizen[j] = H;
                            }

                            for (int b = -half; b <= half; b++) {
                                if (i >= half && i + half < e.seq.length) {

                                    int nb = aaIndex(e.seq[i + b]);
                                    if (nb >= 0) {
                                        model.getMatrix(H)[nb][b + half] += 1;
                                    }
                                }
                            }
                        }
                    }
                }

                if (e.ss[i] == 'E') {

                    for (int j = 0; j < aa.length; j++) {
                        if (e.seq[i] == aa[j]) {

                            int E = Ematrizen[j];
                            if (E == -1) {
                                E = model.addMatrix(aa[j] + ",E");
                                Ematrizen[j] = E;
                            }

                            for (int b = -half; b <= half; b++) {
                                if (i >= half && i + half < e.seq.length) {


                                    int nb = aaIndex(e.seq[i + b]);
                                    if (nb >= 0) {
                                        model.getMatrix(E)[nb][b + half] += 1;
                                    }
                                }
                            }
                        }
                    }
                }

                if (e.ss[i] == 'C') {

                    for (int j = 0; j < aa.length; j++) {
                        if (e.seq[i] == aa[j]) {

                            int C = Cmatrizen[j];
                            if (C == -1) {
                                C = model.addMatrix(  aa[j] + ",C");
                                Cmatrizen[j] = C;
                            }

                            for (int b = -half; b <= half; b++) {
                                if (i >= half && i + half < e.seq.length) {

                                    int nb = aaIndex(e.seq[i + b]);
                                    if (nb >= 0) {
                                        model.getMatrix(C)[nb][b + half] += 1;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return model;
    }
}