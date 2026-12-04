import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class Main extends GorPredictor{
    public static void main(String[] args) {
        String modelPath = null;
        String fastaPath = null;
        String format = null;
        String mafpath = null;
        boolean showProbs = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--model": modelPath = args[i+1]; break;
                case "--format": format  = args[i+1]; break;
                case "--seq": fastaPath = args[i+1]; break;
                case "--maf": mafpath = args[i+1]; break;
                case "--probabilities": showProbs = true; break;
            }
        }

        if (modelPath == null || (fastaPath == null && mafpath == null) || format == null) {
            System.err.println("output or input is null");
            System.exit(1);
        }


        File model = new File(modelPath);

        String firstLine = "";
        try (Scanner sc = new Scanner(model)) {
            if (sc.hasNextLine()) firstLine = sc.nextLine().trim();
        } catch (Exception e) {
            System.err.println("Could not read model file");
            System.exit(1);
        }

        ArrayList<ProteinData> out = new ArrayList<>();

        if(mafpath != null) {
            File alignmentFolder = new File(mafpath);

            if (firstLine.equals("// Matrix3D")) {
                out = GOR5.startGor1(alignmentFolder, model, showProbs);
            } else if (firstLine.equals("// Matrix4D")) {
                out = GOR5.startGor3(alignmentFolder, model, showProbs);
            } else if (firstLine.equals("// Matrix6D")) {
                out = GOR5.startGor4(alignmentFolder, model, showProbs);
            } else {
                System.err.println("Unknown model type: " + firstLine);
                System.exit(1);
            }
        } else {
            File fasta = new File(fastaPath);

            if (firstLine.equals("// Matrix3D")) {
                out = GOR1.Gor1(fasta, model, showProbs);
            } else if (firstLine.equals("// Matrix4D")) {
                out = GOR3.Gor3(fasta, model, showProbs);
            } else if (firstLine.equals("// Matrix6D")) {
                GOR4 gor4 = new GOR4();
                out = GOR4.Gor4(fasta, model, showProbs);
            } else {
                System.err.println("Unknown model type: " + firstLine);
                System.exit(1);
            }
        }
        for (ProteinData p : out) {
            if (showProbs) {
                if (format.equalsIgnoreCase("txt")){
                    if (mafpath != null){ p.print(true, true);}
                    else { p.print(true, false);}
                }
                else if (format.equalsIgnoreCase("html")) {
                    if(mafpath != null){ p.print("html", true, true);}
                    else{ p.print("html", true, false);}
                    }
            } else {
                if (format.equalsIgnoreCase("txt"))        {
                    if(mafpath != null){ p.print(false, true);}
                    else{ p.print( false, false);}
                }
                else if (format.equalsIgnoreCase("html")) { p.print("html", false, false);
                    if(mafpath != null){ p.print(false, true);}
                    else{ p.print( false, false);}
                }
            }
        }
    }
}