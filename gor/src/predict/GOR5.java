import java.io.File;
import java.util.ArrayList;

public class GOR5 {
    public static ArrayList<ProteinData> startGor1 (File alinments, File model, boolean probs){
        GOR1 model1 = new GOR1();
        model1.matrixReader(model);

        ArrayList<AlnEntry.Entry> alignments = AlnEntry.alnReader(alinments);
        ArrayList<ProteinData> proteinsWithPrediction = new ArrayList<>();
        for (AlnEntry.Entry i : alignments){
            StringBuilder seq = new StringBuilder();
            String header = i.id;
            String sequence = i.as;
            String[] homologes = i.homologs;
            seq.append(sequence);

            ProteinData tempProtein =GOR1.Gor5_1(sequence, homologes, header, model1.getCorrectedMatrix() ,probs);
            proteinsWithPrediction.add(tempProtein);


        }
        return proteinsWithPrediction;
    }
    public static ArrayList<ProteinData> startGor3 (File alinments, File model, boolean probs){
        ArrayList<AlnEntry.Entry> alignments = AlnEntry.alnReader(alinments);
        ArrayList<ProteinData> proteinsWithPrediction = new ArrayList<>();
        GOR3 model1 = new GOR3();
        model1.matrixReader(model);

        for (AlnEntry.Entry i : alignments){
            StringBuilder seq = new StringBuilder();
            String header = i.id;
            String sequence = i.as;
            String[] homologes = i.homologs;
            seq.append(sequence);


            ProteinData tempProtein =GOR3.Gor5_3(sequence, homologes, header, model1.getCorrectedMatrix() ,probs);
            proteinsWithPrediction.add(tempProtein);


        }
        return proteinsWithPrediction;

    }
    public static ArrayList<ProteinData> startGor4 (File alinments, File model, boolean probs){
        ArrayList<AlnEntry.Entry> alignments = AlnEntry.alnReader(alinments);
        ArrayList<ProteinData> proteinsWithPrediction = new ArrayList<>();
        GOR4 model1 = new GOR4();
        model1.matrixReader(model);

        for (AlnEntry.Entry i : alignments){
            StringBuilder seq = new StringBuilder();
            String header = i.id;
            String sequence = i.as;
            String[] homologes = i.homologs;
            seq.append(sequence);


            ProteinData tempProtein =GOR4.Gor5_4(sequence, homologes, header,probs, model1.getMatrixes(), model1.getMatrixes2());
            proteinsWithPrediction.add(tempProtein);


        }
        return proteinsWithPrediction;

    }



}
