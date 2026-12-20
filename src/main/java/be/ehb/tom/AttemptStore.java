package be.ehb.tom;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class AttemptStore {
    private final List<LoginAttempt> attempts = new CopyOnWriteArrayList<>();

    public void add(LoginAttempt attempt){
        attempts.add(attempt);
    }

    public List<LoginAttempt> getAll(){
        return  attempts;
    }
}
