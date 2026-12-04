import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Objects;

public class Train_main {
    public static void main(String[] args) {

      String input = null;
      String output = null;
      String method = null;


            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--db": input = args[i+1]; break;
                    case "--method":method  = args[i+1]; break;
                    case "--model": output = args[i+1]; break;
                }
            }

        if(input ==  null || output == null){
            System.err.println("output or input is null");
            
        }

        if(!Objects.equals(method, "gor1") && !Objects.equals(method, "gor3") && !Objects.equals(method, "gor4")){
            System.err.println("Richtige Gor-Version angeben (Gor1, Gor3, Gor4)");

        }



        if(Objects.equals(method, "--model")){method = "gor1";}
        if(method.equals("gor1")) {
            readdb reader = new readdb();
            TrainGor1 c = new TrainGor1();

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(output))) {
                bw.write((c.train(reader.read(input))).toString("// Matrix3D"));
                bw.newLine();

            } catch (IOException e) {
                System.err.println("output falsch");
            }
        }


        if(method.equals("gor3")) {
            readdb reader = new readdb();
            TrainGor3 c = new TrainGor3();



            try (BufferedWriter bw = new BufferedWriter(new FileWriter(output))) {
                Model m = c.train(reader.read(input));
                m.sortMatrizen("gor3");
                bw.write(m.toString("// Matrix4D"));
                bw.newLine();

            } catch (IOException e) {
                System.err.println("output falsch");
            }
        }

        if(method.equals("gor4")) {
            readdb reader = new readdb();
            TrainGor4 c = new TrainGor4();
            TrainGor3 c2 = new TrainGor3();



            try (BufferedWriter bw = new BufferedWriter(new FileWriter(output))) {
                Model m = c.train(reader.read(input));
                Model gor3 =c2.train(reader.read(input));
                gor3.sortMatrizen("gor3");
                m.sortMatrizen("gor4");
                bw.write(m.toString("// Matrix6D"));
                bw.write(gor3.toString("// Matrix4D"));
                bw.newLine();

            } catch (IOException e) {
                System.err.println("output falsch");
            }
        }

    }
}