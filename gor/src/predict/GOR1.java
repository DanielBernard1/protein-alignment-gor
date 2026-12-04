
import java.io.File;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class GOR1 extends GorPredictor {
    private static Integer [][][] matrix;
    private static Double [][][] CorrectedMatrix;
    private static Double[] correction = new Double[3];


    public Double[][][] getCorrectedMatrix() {
        return CorrectedMatrix;
    }

    public static void matrixReader (File file) {

        Integer[][][] matrixTemp = new Integer[3][20][WINDOW_SIZE];
        Integer[][] temp = new Integer[20][WINDOW_SIZE];
        int counter = 0;
        boolean isInitiated = false;
        try (Scanner myReader = new Scanner(file)){
            while (myReader.hasNextLine()) {
                String line = myReader.nextLine();

                if (line.isEmpty()) continue;
                String[] weights = line.split("\\t");

                if (line.startsWith("A")) {
                    if (!isInitiated) {
                        isInitiated = true;

                    } else {
                        matrixTemp[counter] = temp;
                        counter++;
                        temp = new Integer[20][WINDOW_SIZE];
                    }
                }

                char as = line.charAt(0);
                if(!AS_TO_INDEX.containsKey(as)) continue;
                Integer row = getAsToIndex(as);
                for (int i = 1; i < weights.length; i++) {
                    temp[row][i-1] = Integer.parseInt(weights[i]);
                }
                for (int i = 1; i < weights.length; i++) {
                    temp[row][i-1] = Integer.parseInt(weights[i]);
                }


            }
            matrixTemp[2] = temp;
        }catch (Exception e) {
            System.err.println("An error occurred when reading the matrix file");
            e.printStackTrace();
        }
        matrix = matrixTemp;

        double countH = sum(matrix[helixIndex]);
        double countE = sum(matrix[sheetIndex]);
        double countC = sum(matrix[coilIndex]);
        double total = countH + countE + countC;
        correction[helixIndex] = Math.log((total -countH)/countH);
        correction[sheetIndex] = Math.log((total -countE)/countE);
        correction[coilIndex] = Math.log((total -countC)/countC);
        CorrectedMatrix=correctMatrix(matrix, correction);
    }
    public static ArrayList<ProteinData> Gor1(File fasta, File trainingData, boolean probs) {
        HashMap<String,String> fastas = fastaReader(fasta);
        matrixReader (trainingData);

        ArrayList<ProteinData> proteinsWithPrediction = new ArrayList<>();
        fastas.forEach((key, value) -> {
            StringBuilder seq = new StringBuilder();
            seq.append(value);
            double[] sumC = new double[seq.length()];
            double[] sumE = new double[seq.length()];
            double[] sumH = new double[seq.length()];
            double[][] scores = Gor1predict(seq.toString(), CorrectedMatrix );
            int seqPos = 0;
            for (int i = 0; i < seq.length(); i++) {
                sumC[i] += scores[coilIndex][seqPos];
                sumE[i] += scores[sheetIndex][seqPos];
                sumH[i] += scores[helixIndex][seqPos];
                seqPos++;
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
    public static ProteinData Gor5_1(String seq, String[] homologs, String header, Double [][][] matrix,  boolean probs){

        double[] sumC = new double[seq.length()];
        double[] sumE = new double[seq.length()];
        double[] sumH = new double[seq.length()];

        double[][] scoresSeq = Gor1predict(seq.toString(), matrix);
        for (int i = 0; i < seq.length(); i++) {
            sumC[i] += scoresSeq[coilIndex][i];
            sumE[i] += scoresSeq[sheetIndex][i];
            sumH[i] += scoresSeq[helixIndex][i];
        }

        for (String homolog : homologs) {
            double[][] scores = Gor1predict(homolog, matrix);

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




    public static double[][] Gor1predict(String sequence, Double[][][] matrix){
        StringBuilder seq = new StringBuilder();
        String overlapProof = "________" + sequence + "________";
        seq.append(overlapProof);
        double[] scoresH = new double[sequence.length()];
        double[] scoresE = new double[sequence.length()];
        double[] scoresC = new double[sequence.length()];
        int pos = 0;

        for (int i = STEPS; i < seq.length()-STEPS; i++) {
            String window = seq.substring(i - STEPS, i + STEPS + 1);

            double valueC = calculateWindow(matrix[coilIndex], window);
            double valueE = calculateWindow(matrix[sheetIndex], window);
            double valueH = calculateWindow(matrix[helixIndex], window);

            scoresC[pos] = valueC;
            scoresE[pos] = valueE;
            scoresH[pos] = valueH;
            pos++;
        }
        double[][] allScores= new double[3][sequence.length()];
        allScores[coilIndex] = scoresC;
        allScores[sheetIndex] = scoresE;
        allScores[helixIndex] = scoresH;
        return allScores;
    }







}
