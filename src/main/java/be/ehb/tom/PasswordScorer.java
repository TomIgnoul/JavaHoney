package be.ehb.tom;

import com.nulabinc.zxcvbn.AttackTimes;
import com.nulabinc.zxcvbn.Strength;
import com.nulabinc.zxcvbn.Zxcvbn;

public class PasswordScorer {
    private final Zxcvbn zxcvbn = new Zxcvbn();

    public synchronized Strength measure(String password){
        return zxcvbn.measure(password);
    };


}
