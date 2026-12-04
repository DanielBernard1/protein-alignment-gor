import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {

        String predictionfile = null;
        String reference = null;
        String summaryout = null;
        String detailout = null;

        Boolean html = false;

        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "-p": predictionfile = args[i+1]; break;
                case "-r": reference = args[i+1]; break;
                case "-s": summaryout = args[i+1]; break;
                case "-d": detailout = args[i+1]; break;
                case "-f": html = args[i+1].equals("html"); break;
            }
        }

        dbreader reader = new dbreader();
        dbreader reader2 = new dbreader();

        List<entry> predicts = reader.read(predictionfile);
        List<entry> references = reader2.read(reference);
        List<bundle> bundles = new ArrayList<>();

        for (entry p : predicts) {
            for (entry r : references) {
                if (p.header.equals(r.header)) {
                    if (p.ss.length <= 16 || r.ss.length <= 16 || r.seq.length <= 16) continue;
                    bundle a = new bundle(
                            p.header,
                            Arrays.copyOfRange(p.ss, 8, p.ss.length - 8), // pred
                            Arrays.copyOfRange(r.ss, 8, r.ss.length - 8),// ref
                            Arrays.copyOfRange(r.seq, 8, r.seq.length - 8), // seq
                            r.ss       // fullref
                    );
                    bundles.add(a);   //paare von header, geschnittener ss, geschnittener ss aus referenz
                    /*
                   bundle a = new bundle(p.header,p.ss,r.ss,r.seq,r.ss);
                    bundles.add(a);*/
                }
            }
        }


        List<String> allQ3   = new ArrayList<>();
        List<String> allSOV  = new ArrayList<>();
        List<String> allQH   = new ArrayList<>();
        List<String> allQE   = new ArrayList<>();
        List<String> allQC   = new ArrayList<>();
        List<String> allSOVH = new ArrayList<>();
        List<String> allSOVE = new ArrayList<>();
        List<String> allSOVC = new ArrayList<>();

        try (BufferedWriter bwDetail = new BufferedWriter(new FileWriter(detailout))) {
            for (bundle a : bundles) {

                // Q3 matches
                float matchesH = 0;
                float matchesE = 0;
                float matchesC = 0;

                for (int i = 0; i < a.ref.length; i++) {
                    if (a.ref[i] == a.pred[i] && a.pred[i] == 'H') matchesH++;
                    if (a.ref[i] == a.pred[i] && a.pred[i] == 'E') matchesE++;
                    if (a.ref[i] == a.pred[i] && a.pred[i] == 'C') matchesC++;
                }

                int N = a.ref.length;

                int NH = 0;
                int NE = 0;
                int NC = 0;


                // SOV segments
                List<segment> predseg = segment.getSegments(a.pred); //Liste mit (typ,anfang,ende,partner )
                List<segment> refseg  = segment.getSegments(a.ref);

                float summe  = 0;
                float summeH = 0;
                float summeE = 0;
                float summeC = 0;

                float Ncount = 0;
                float NcountE = 0;
                float NcountH = 0;
                float NcountC = 0;

                for (segment sr : refseg) {
                    float best = 0;



                    if (sr.type == 'H') NH += sr.length();
                    if (sr.type == 'E') NE += sr.length();
                    if (sr.type == 'C') NC += sr.length();


                    for (segment sp : predseg) {
                        if (sp.type != sr.type) continue;
                        float minOV = Math.min(sp.end, sr.end) - Math.max(sp.start, sr.start) + 1;
                        float maxOV = Math.max(sp.end, sr.end) - Math.min(sp.start, sr.start) + 1;
                        if (minOV > 0) {
                            float delta = Math.min(
                                    Math.min(maxOV - minOV, minOV),
                                    Math.min(sr.length() / 2, sp.length() / 2)
                            );

                            float contrib = ((minOV + delta) / maxOV) * sr.length();
                                best += contrib;
                            Ncount += sr.length();
                            if(sp.type == 'H'){
                                NcountH += sr.length();
                            }
                            if(sp.type == 'E'){
                                NcountE += sr.length();
                            }
                            if(sp.type == 'C'){
                                NcountC += sr.length();
                            }
                            sr.partner = true;

                        }
                    }
                    summe += best;

                    if (sr.type == 'H') summeH += best;
                    if (sr.type == 'E') summeE += best;
                    if (sr.type == 'C') summeC += best;
                }

                for(segment sr : refseg) {
                   if(!sr.partner){
                       Ncount += sr.length();
                       if(sr.type == 'H'){
                           NcountH += sr.length();
                       }
                       if(sr.type == 'E'){
                           NcountE += sr.length();
                       }
                       if(sr.type == 'C'){
                           NcountC += sr.length();
                       }
                   }
                }

                String Q3H  = NH > 0 ? String.valueOf((matchesH / NH) * 100) : "-";
                String Q3E  = NE > 0 ? String.valueOf((matchesE / NE) * 100) : "-";
                String Q3C  = NC > 0 ? String.valueOf((matchesC / NC) * 100) : "-";
                String Q3   = N > 0 ? String.valueOf((matchesC + matchesE + matchesH) / N * 100) : "-";

                String SOV  = Ncount > 0 ? String.valueOf((summe  / Ncount) * 100) : "-";
                String SOVH = NcountH > 0 ? String.valueOf((summeH / NcountH)   * 100) : "-";
                String SOVE = NcountE > 0 ? String.valueOf((summeE / NcountE)   * 100) : "-";
                String SOVC = NcountC > 0 ? String.valueOf((summeC / NcountC)   * 100) : "-";

                allQ3.add(Q3);
                allSOV.add(SOV);
                allQH.add(Q3H);
                allQE.add(Q3E);
                allQC.add(Q3C);
                allSOVH.add(SOVH);
                allSOVE.add(SOVE);
                allSOVC.add(SOVC);
        //detail
                bwDetail.write("> " + a.header + "  " + round(Q3) + "  " + round(SOV) + "  " + round(Q3H) + "  " + round(Q3E) + "  " + round(Q3C) + "  " + round(SOVH) + "  " + round(SOVE) + "  " + round(SOVC));
                bwDetail.newLine();
                bwDetail.write("AS " + new String(a.seq));
                bwDetail.newLine();
                bwDetail.write("PS " + new String(a.pred));
                bwDetail.newLine();
                bwDetail.write("SS " + new String(a.ref));
                bwDetail.newLine();
                bwDetail.newLine();
                bwDetail.newLine();
            }
        } catch (IOException e) {
            System.err.println("detail output falsch");
        }
//Summary
        int proteincount = bundles.size();
        int sumproteinlen = 0;
        int sumpredictedpos = 0;


        for (bundle a : bundles) {
            sumproteinlen += a.ref.length;
            sumpredictedpos += a.pred.length;
        }

        float meanproteinlen = (float) sumproteinlen / proteincount;


        System.out.println(proteincount);
        System.out.println(meanproteinlen);
        System.out.println(sumproteinlen);
        System.out.println(sumpredictedpos);

        System.out.println( mean(allQ3));
        System.out.println( sd(allQ3));
        System.out.println( mean(allSOV));
        System.out.println( sd(allSOV));

        System.out.println( mean(allQC));
        System.out.println( sd(allQC));
        System.out.println( mean(allQE));
        System.out.println( sd(allQE));
        System.out.println( mean(allQH));
        System.out.println( sd(allQH));

        System.out.println( mean(allSOVC));
        System.out.println( sd(allSOVC));
        System.out.println( mean(allSOVE));
        System.out.println( sd(allSOVE));
        System.out.println( mean(allSOVH));
        System.out.println( sd(allSOVH));

    }

    static float mean(List<String> list) {
        float sum = 0;
        int count = 0;
        for (String v : list) {
            if (!v.equals("-")) {
                sum += Float.parseFloat(v); count++; }
        }
        return sum / count;
    }

    static float sd(List<String> list) {

        float m = mean(list);
        float sum = 0;
        int count = 0;
        for (String v : list){
            if (!v.equals("-")) {
                sum += (Float.parseFloat(v) - m) * (Float.parseFloat(v) - m);
                count++; }
        }
        return (float) Math.sqrt(sum / count);
    }

    static String round(String val) {
        if (val == "-") return val;
        float valint = Float.parseFloat(val);
        return String.valueOf(Math.round(valint * 10) / 10.0);
    }


}