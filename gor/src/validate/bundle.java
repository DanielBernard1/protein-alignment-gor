    public class bundle {
        String header;
        char[] pred;
        char[] ref;
        char[] seq;
        char[]fullref;


        public bundle(String header, char[] pred, char[] ref, char[] seq, char[] fullref) {
            this.header = header;
            this.pred = pred;
            this.ref = ref;
            this.seq = seq;
            this.fullref = fullref;
        }
    }
