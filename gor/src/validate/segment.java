import java.util.ArrayList;
import java.util.List;

public class segment {

    char type;
    int start;
    int end;
    boolean partner = false;

    public segment(char type, int start, int end , boolean partner) {
        this.type = type;
        this.start = start;
        this.end = end;
        this.partner = partner;
    }

    public int length() {
        return end - start + 1;
    }

    @Override
    public String toString() {
        return type + ": " + start + "-" + end;
    }


   static  List<segment> getSegments(char[] ss) {
        List<segment> result = new ArrayList<>();
        int i = 0;
        while (i < ss.length) {
            char type = ss[i];
            int start = i;
            while (i < ss.length && ss[i] == type){
                i++;}
            result.add(new segment(type, start, i-1,false));
        }
        return result;
    }
}
