import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

public class GOR4 extends GorPredictor{
    static Double [][][][][][] matrixes;
    static Double [][][][] matrixes2;
    static File matrixInput;
    static File input
            ;
    static Double[][][] correctedValues;
    static Double[][][][][][] correctedMatrixes;
    static Double[][] correctedValues2;
    static Double[][][][] correctedMatrixes2;
    static ArrayList<AlnEntry.Entry> alignments = new ArrayList<>();
    public Double[][][][][][] getMatrixes() {
        return matrixes;
    }
    public Double[][][][] getMatrixes2() {
        return matrixes2;
    }
    public static void matrixReader (File input) {
        matrixes = new Double[3][20][20][17][20][17];
        matrixes2 = new Double[20][3][20][WINDOW_SIZE];
        int currentStruct = 0;
        int currentAS1 = 0;
        int currentAS2 = 0;
        int currentPos = 0;

        int counter = 0;
        int counterLoop = 0;


        int counterAS = 0;
        boolean isInitialized = false;
        boolean Gor3 = false;

        try (Scanner myReader = new Scanner(input)) {

            Double[][] currentMatrix2 = new Double[20][WINDOW_SIZE];
            Double[][][][] currentMatrix = new Double[20][3][20][WINDOW_SIZE];

            while (myReader.hasNextLine()) {
                String line = myReader.nextLine();
                if (line.isEmpty()) continue;
                if (line.charAt(0) == '/') continue;
                if (line.matches("^=([A-Z]),([A-Z]),([A-Z]),(-?\\d+)=$")) {
                    String[] header = line.replace("=", "").split(",");
                    currentStruct = indexforstruct(header[0].charAt(0));
                    currentAS1 = getAsToIndex(header[1].charAt(0));
                    currentAS2 = getAsToIndex(header[2].charAt(0));
                    currentPos = Integer.parseInt(header[3]) +8;
                    counterAS = 0;
                    continue;

                }

                if (line.matches("^=([A-Z]),([A-Z])=$")) {
                    Gor3 = true;
                    if (!isInitialized) {isInitialized = true; counter= 0; continue; }

                    if (counter == 0) {

                        matrixes2[counterLoop][0] = currentMatrix2;
                        counter++;
                        currentMatrix2 = new Double[20][WINDOW_SIZE];

                    } else if (counter == 1) {
                        matrixes2[counterLoop][1] = currentMatrix2;
                        counter++;
                        currentMatrix2 = new Double[20][WINDOW_SIZE];
                    } else if (counter == 2) {
                        matrixes2[counterLoop][2] = currentMatrix2;
                        counter = 0;
                        counterLoop++;
                        currentMatrix2 = new Double[20][WINDOW_SIZE];
                    }
                    continue;
                }
                if (AS_TO_INDEX.get(line.charAt(0)) == null) continue;
                String[] weights = line.split("\\t");

                if(!Gor3){
                    for (int i = 1; i < weights.length; i++) {
                        matrixes[currentStruct][currentAS1][currentAS2][currentPos][counterAS][i - 1] = Double.parseDouble(weights[i]);
                    }
                    counterAS++;
                    if (counterAS == 20) {
                        counterAS = 0;
                    }
                } else {
                    for (int i = 1; i < weights.length; i++) {
                        currentMatrix2[counterAS][i - 1] = Double.parseDouble(weights[i]);
                    }
                    counterAS++;
                    if (counterAS == 20) {
                        counterAS = 0;
                    }

                }


            }
            matrixes2[counterLoop][counter] = currentMatrix2;
        } catch (Exception e) {
            System.err.println("An error occurred when reading the matrix file");
            e.printStackTrace();
        }

    }
    public static double[][] Gor4predict(String sequence, Double[][][][][][] matrix, Double[][][][] matrix2) {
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
            double valueC = 0;
            double valueE = 0;
            double valueH = 0;
            double valueC2 = 0;
            double valueE2 = 0;
            double valueH2 = 0;


            double epsilon = 0.001;
            double korrigiert = (2.0/(2*STEPS+1));
            double korrigiert2 = ((2.0*STEPS-1)/(2*STEPS+1));

            int indexOfCenterAs = getAsToIndex(center);


            for (int posA1 = 0; posA1 < window.length(); posA1++) {
                char baseA = window.charAt(posA1);
                if (AS_TO_INDEX.get(baseA) == null) continue;
                int baseAint = getAsToIndex(baseA);

                for (int posA2 = posA1+1; posA2 < window.length(); posA2++) {
                    char baseB = window.charAt(posA2);
                    if (AS_TO_INDEX.get(baseB) == null) continue;
                    int baseBint = getAsToIndex(baseB);


                    double C = (matrix[coilIndex][indexOfCenterAs][baseAint][posA1][baseBint][posA2] + epsilon) ;
                    double E = (matrix[sheetIndex][indexOfCenterAs][baseAint][posA1][baseBint][posA2] + epsilon);
                    double H = (matrix[helixIndex][indexOfCenterAs][baseAint][posA1][baseBint][posA2] + epsilon);
                    valueC +=  (Math.log(C /(E+H)));
                    valueE +=  (Math.log(E/(C+H)));
                    valueH +=  (Math.log(H/(C+E)));


                }
                double C2 = matrix2[indexOfCenterAs][coilIndex][baseAint][posA1] +epsilon;
                double E2 = matrix2[indexOfCenterAs][sheetIndex][baseAint][posA1] + epsilon;
                double H2 = matrix2[indexOfCenterAs][helixIndex][baseAint][posA1] +epsilon;
                valueC2 +=  ( Math.log(C2 /(E2+H2)) );
                valueE2 +=  (Math.log(E2/ (C2+H2)));
                valueH2 +=  (Math.log(H2/ (E2 + C2 )));
            }


            scoresC[pos] = (  valueC  *korrigiert) - ( valueC2 * korrigiert2);
            scoresE[pos] =  ( valueE * korrigiert) - ( valueE2 * korrigiert2);
            scoresH[pos] = ( valueH * korrigiert) - (valueH2 * korrigiert2);
            pos++;
        }
        double[][] allScores= new double[3][seq.length()];
        allScores[coilIndex] = scoresC;
        allScores[sheetIndex] = scoresE;
        allScores[helixIndex] = scoresH;

        return allScores;
    }




    public static ProteinData Gor5_4(String seq, String[] homologs, String header, boolean probs, Double [][][][][][] matrix, Double [][][][] matrix2) {
        double[] sumC = new double[seq.length()];
        double[] sumE = new double[seq.length()];
        double[] sumH = new double[seq.length()];
        double[][] scoresSeq = Gor4predict(seq, matrix, matrix2);
        for (int i = 0; i < seq.length(); i++) {
            sumC[i] += scoresSeq[coilIndex][i];
            sumE[i] += scoresSeq[sheetIndex][i];
            sumH[i] += scoresSeq[helixIndex][i];
        }

        for (String homolog : homologs) {
            double[][] scores = Gor4predict(  homolog, matrix, matrix2 );
            for (int i = 0; i < homolog.length() && i < seq.length(); i++) {
                if (homolog.charAt(i) == '-') continue;
                sumC[i] += scores[coilIndex][i];
                sumE[i] += scores[sheetIndex][i];
                sumH[i] += scores[helixIndex][i];
            }
        }
        StringBuilder struct =new StringBuilder();
        StringBuilder builderH= new StringBuilder();
        StringBuilder builderE= new StringBuilder();
        StringBuilder builderC= new StringBuilder();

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
        ProteinData temp = new ProteinData(header, seq.toString(),struct.toString(), builderH.toString(), builderE.toString(), builderC.toString());

        return temp;




    }
    public static ArrayList<ProteinData> Gor4(File fasta, File trainingData, boolean probs) {
        HashMap<String,String> fastas = fastaReader(fasta);
        matrixReader (trainingData);

        ArrayList<ProteinData> proteinsWithPrediction = new ArrayList<>();
        fastas.forEach((key, value) -> {
            StringBuilder seq = new StringBuilder();
            seq.append(value);
            double[] sumC = new double[seq.length()];
            double[] sumE = new double[seq.length()];
            double[] sumH = new double[seq.length()];


            double[][] scores = Gor4predict(seq.toString(), matrixes, matrixes2);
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








}
