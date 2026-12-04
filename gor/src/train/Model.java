import java.util.*;

public class Model {
    private final int windowSize;
    private final List<int[][]> matrizen = new ArrayList<>();
    private final List<String> namen = new ArrayList<>();




    public Model(int windowSize) {
        this.windowSize = windowSize;
    }


    public int addMatrix(String name) {
        matrizen.add(new int[20][windowSize]);
        namen.add(name);
        return matrizen.size() - 1;
    }

    public int[][] getMatrix(int index) {
        return matrizen.get(index);
    }

    public int[][] getMatrix(String name) {
        int idx = namen.indexOf(name);
        if (idx == -1) return null;
        return matrizen.get(idx);
    }

    public void sortMatrizen(String gorversion) {

        HashMap<String, int[][]> map = new HashMap<>();
        for (int i = 0; i < namen.size(); i++) {
            map.put(namen.get(i), matrizen.get(i));
        }

        if(Objects.equals(gorversion, "gor4")){
            Collections.sort(namen, new GOR4vergleich());}
        else{
            Collections.sort(namen);


        }




            for (int i = 0; i < namen.size(); i++) {
            String name = namen.get(i);
            int[][] matrix = map.get(name);
            matrizen.set(i, matrix);
        }
    }




    public String toString(String Matrixvers) {
        StringBuilder sb = new StringBuilder();
        char[] aa = {'A','C','D','E','F','G','H','I','K','L','M','N','P','Q','R','S','T','V','W','Y'};
        sb.append(Matrixvers + "\n\n");
        for (int m = 0; m < matrizen.size(); m++) {
            sb.append("=").append(namen.get(m)).append("=\n\n");
            int[][] M = matrizen.get(m);

            for (int i = 0; i < M.length; i++) {
                sb.append(aa[i]).append("\t");
                for (int j = 0; j < M[i].length; j++) {
                    sb.append(M[i][j]).append('\t');
                }
                sb.append('\n');
            }
            sb.append("\n");
            if(Matrixvers != "// Matrix6D"){
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
