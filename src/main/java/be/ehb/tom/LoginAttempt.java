package be.ehb.tom;

import java.time.Instant;


public record LoginAttempt(Instant time, String ip, String username, String password, int score, String crackTime) {}


