import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class GOR3 extends GorPredictor {
    static Integer [][][][] matrixes;


    public Integer[][][][] getCorrectedMatrix() {
        return matrixes;
    }
    public static void matrixReader (File input) {

        matrixes  = new Integer[20][3][20][WINDOW_SIZE];
        int counter = 0;
        int counterLoop =0;
        int counterAS = 0;
        boolean isInitialized = false;

        try (Scanner myReader = new Scanner(input)){

            Integer[][] currentMatrix = new Integer[20][WINDOW_SIZE];

            while (myReader.hasNextLine()) {
                String line = myReader.nextLine();
                if (line.isEmpty()) continue;
                if (line.charAt(0) == '/') continue;
                if (line.matches("^=([A-Z]),([A-Z])=$")){
                    if (!isInitialized){
                        isInitialized = true;
                        continue;

                    }


                    if (counter ==0 ){
                        matrixes[counterLoop][0]=currentMatrix;
                        counter++;
                        currentMatrix = new Integer[20][WINDOW_SIZE];
                    }else if (counter ==1 ){
                        matrixes[counterLoop][1]=currentMatrix;
                        counter++;
                        currentMatrix = new Integer[20][WINDOW_SIZE];
                    }else if (counter ==2 ){
                        matrixes[counterLoop][2]=currentMatrix;
                        counter =0;
                        counterLoop++;
                        currentMatrix = new Integer[20][WINDOW_SIZE];
                    }
                    continue;
                }
                if (AS_TO_INDEX.get(line.charAt(0))== null) continue;
                String[] weights = line.split("\\t");

                for (int i = 1; i < weights.length; i++) {
                    currentMatrix[counterAS][i-1] = Integer.parseInt(weights[i]);
                }
                counterAS++;
                if (counterAS == 20){counterAS = 0;}


            }
            matrixes[counterLoop][2]=currentMatrix;
        }catch (Exception e) {
            System.err.println("An error occurred when reading the matrix file");
            e.printStackTrace();
        }




    }
    public static double[][] setCorrectedValues(Integer[][][][] matrixesInput){

        double[][] corrected = new double[20][3];
        for (int i = 0; i < 20; i++) {
            double eps = 0.001;
            double countH = 0;
            double countE = 0;
            double countC = 0;

            for (int j = 0; j < 20; j++) {
                for (int pos = 0; pos < WINDOW_SIZE; pos++) {
                    countH += matrixesInput[i][0][j][pos];
                    countE += matrixesInput[i][1][j][pos];
                    countC += matrixesInput[i][2][j][pos];
                }
            }
            double total = countH + countE + countC;
            corrected[i][0] = Math.log((total - countH + eps) / (countH + eps));
            corrected[i][1] = Math.log((total - countE + eps) / (countE + eps));
            corrected[i][2] = Math.log((total - countC + eps) / (countC + eps));

        }
        return corrected;

    }
    public static Double[][][][] correctMatrix(Integer[][][][] matrixesInput, double[][] corrected) {
        Double[][][][] outputcorrected = new Double[20][3][20][WINDOW_SIZE];
        double epsilon = 0.001;

        for (int i = 0; i < 20; i ++) {
            for (int j = 0; j < 20; j++) {
                for (int pos = 0; pos < WINDOW_SIZE; pos++) {
                    double h = matrixesInput[i][0][j][pos] +epsilon;
                    double e = matrixesInput[i][1][j][pos] +epsilon;
                    double c = matrixesInput[i][2][j][pos] +epsilon;

                    outputcorrected[i][0][j][pos] = Math.log(h / (e + c)) + corrected[i][0];
                    outputcorrected[i][1][j][pos] = Math.log(e / (h + c)) + corrected[i][1];
                    outputcorrected[i][2][j][pos] = Math.log(c / (h + e)) + corrected[i][2];
                }
            }
        }
        return  outputcorrected;

    }
    public static double[][] Gor3predict(String sequence, Double[][][][] matrix){
        StringBuilder seq = new StringBuilder();
        String overlapProof = "________" + sequence + "________";
        seq.append(overlapProof);
        double[] scoresH = new double[sequence.length()];
        double[] scoresE = new double[sequence.length()];
        double[] scoresC = new double[sequence.length()];
        int pos = 0;

        for (int i = STEPS; i < seq.length()-STEPS; i++) {
            String window = seq.substring(i - STEPS, i + STEPS + 1);
            char center = seq.charAt(i);

            if (AS_TO_INDEX.get(center) == null) {
                scoresH[pos] = 0;
                scoresE[pos] = 0;
                scoresC[pos] = 0;
                pos++;
                continue;
            }
            int indexOfCenterAs =  getAsToIndex(center);

            double valueC = calculateWindow(matrix[indexOfCenterAs][0] ,window);
            double valueE = calculateWindow(matrix[indexOfCenterAs][1] ,window);
            double valueH = calculateWindow(matrix[indexOfCenterAs][2] ,window);
            scoresC[pos] = valueC;
            scoresE[pos] = valueE;
            scoresH[pos] = valueH;
            pos++;

        }

        double[][] allScores= new double[3][seq.length()];
        allScores[coilIndex] = scoresC;
        allScores[sheetIndex] = scoresE;
        allScores[helixIndex] = scoresH;
        return allScores;
    }
    public static ArrayList<ProteinData> Gor3(File fasta, File trainingData, boolean probs) {
        HashMap<String,String> fastas = fastaReader(fasta);
        matrixReader (trainingData);

        ArrayList<ProteinData> proteinsWithPrediction = new ArrayList<>();
        fastas.forEach((key, value) -> {
            StringBuilder seq = new StringBuilder();
            seq.append(value);
            double[] sumC = new double[seq.length()];
            double[] sumE = new double[seq.length()];
            double[] sumH = new double[seq.length()];


            double[][] scores = Gor3predict(seq.toString(), correctMatrix(matrixes,setCorrectedValues(matrixes)));

            for (int i = 0; i < seq.length(); i++) {
                sumC[i] += scores[coilIndex][i];
                sumE[i] += scores[sheetIndex][i];
                sumH[i] += scores[helixIndex][i];
                ;
            }
            StringBuilder struct = new StringBuilder();
            StringBuilder builderH = new StringBuilder();
            StringBuilder builderE = new StringBuilder();
            StringBuilder builderC = new StringBuilder();
            for (int i = 0; i< seq.length(); i++) {
                double valueC = sumC[i];
                double valueE = sumE[i];
                double valueH = sumH[i];
                double minValue = Math.min(valueE, Math.min(valueC, valueH));
                double maxValue = Math.max(valueE, Math.max(valueC, valueH));
                if (maxValue == valueE) {
                    struct.append("E");
                } else if (maxValue == valueH) {
                    struct.append("H");
                } else {
                    struct.append("C");
                }
                double total = valueC + valueE + valueH - (3 * (minValue));
                int H = (int) Math.round(((valueH - minValue) / total) * 9);
                int E = (int) Math.round(((valueE - minValue) / total) * 9);
                int C = (int) Math.round(((valueC - minValue) / total) * 9);
                builderH.append(H);
                builderE.append(E);
                builderC.append(C);
            }


            if (!probs) {
                proteinsWithPrediction.add(new ProteinData(key, seq.toString(), struct.toString()));
            }else{
                proteinsWithPrediction.add( new ProteinData(key, seq.toString(),struct.toString(), builderH.toString(), builderE.toString(), builderC.toString()));
            }

        });
        return proteinsWithPrediction;

    }
    public static ProteinData Gor5_3(String seq, String[] homologs, String header, Integer [][][][] matrix,  boolean probs){
        double[] sumC = new double[seq.length()];
        double[] sumE = new double[seq.length()];
        double[] sumH = new double[seq.length()];
        Double[][][][] correct = correctMatrix(matrix,setCorrectedValues(matrix));

        double[][] scoresSeq = Gor3predict(seq, correct);
        for (int i = 0; i < seq.length(); i++) {
            sumC[i] += scoresSeq[coilIndex][i];
            sumE[i] += scoresSeq[sheetIndex][i];
            sumH[i] += scoresSeq[helixIndex][i];
        }


        for (String homolog : homologs) {
            double[][] scores = Gor3predict(homolog, correct);
            for (int i = 0; i < homolog.length() && i < seq.length(); i++) {
                if (homolog.charAt(i) == '-') continue;
                sumC[i] += scores[coilIndex][i];
                sumE[i] += scores[sheetIndex][i];
                sumH[i] += scores[helixIndex][i];
            }
        }
        StringBuilder struct = new StringBuilder();
        StringBuilder builderH = new StringBuilder();
        StringBuilder builderE = new StringBuilder();
        StringBuilder builderC = new StringBuilder();

        for (int i = 0; i< seq.length(); i++) {
            double valueC = sumC[i];
            double valueE = sumE[i];
            double valueH = sumH[i];
            double minValue = Math.min(valueE, Math.min(valueC, valueH));
            double maxValue = Math.max(valueE, Math.max(valueC, valueH));
            if (maxValue == valueE) {
                struct.append("E");
            } else if (maxValue == valueH) {
                struct.append("H");
            } else {
                struct.append("C");
            }
            double total = valueC + valueE + valueH - (3 * (minValue));
            int H = (int) Math.round(((valueH - minValue) / total) * 9);
            int E = (int) Math.round(((valueE - minValue) / total) * 9);
            int C = (int) Math.round(((valueC - minValue) / total) * 9);
            builderH.append(H);
            builderE.append(E);
            builderC.append(C);
        }
        if(!probs){return new ProteinData(header, seq.toString(), struct.toString());}
        return new ProteinData(header, seq.toString(),struct.toString(), builderH.toString(), builderE.toString(), builderC.toString());

    }


}
