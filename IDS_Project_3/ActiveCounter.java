import java.util.*;

public class ActiveCounter {
    public static void main(String[] args) {

        int zero = 0, one = 1;
        int cn = 0; // precision value
        int ce = 0; // range value ( cn times 2^ce) 
        Random randomNum = new Random();
        for (int i = 0; i < 1000000; i++) {
            if (cn < Math.pow(2, 16) - 1) {
                double randomValue = zero + (one - zero) * randomNum.nextDouble(); // fetching  a random value
                if (randomValue <= (1/Math.pow(2, ce))) {    //Probility of 1/2^ce ( checking if probability value is greater than or equal to random value)
                    cn+=1;
                }
            } else {
                cn = cn >> 1;   // perform right shift
                ce+=1;
            }
        }
        System.out.println("The final Value of active counter in decimal: " + (int) (cn * Math.pow(2, ce)));
    }
}