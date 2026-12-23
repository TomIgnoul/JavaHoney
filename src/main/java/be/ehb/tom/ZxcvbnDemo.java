package be.ehb.tom;

import com.nulabinc.zxcvbn.Strength;
import com.nulabinc.zxcvbn.Zxcvbn;

import java.util.List;

public class ZxcvbnDemo {
    static void main() {
        Zxcvbn zxcvbn = new Zxcvbn();
        List<String> passwords = List.of("1234", "admin", "P@sw0rd", "correcthorsebatterystaple");

        for (String password : passwords) {
            Strength strength = zxcvbn.measure(password);
            System.out.println(strength);
            System.out.println(password
                    + " | score: " + strength.getScore()
                    + " | crack time: " + strength.getCrackTimesDisplay().getOnlineNoThrottling10perSecond()
                    + " | warning: " + strength.getFeedback().getWarning());
        }
    }
}