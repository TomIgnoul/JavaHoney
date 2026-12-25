# JavaHoney

A small honeypot in Java. It pretends to be a Telnet login (port 2323),
logs every login attempt, scores the password, and writes everything to Excel.

Short-Burst Project - Java Advanced (EhB) - Tom.

## Libraries
- **Netty** (`io.netty:netty-all`) - the fake Telnet server.
- **zxcvbn4j** (`com.nulab-inc:zxcvbn`) - measures the strength of each captured password (score 0–4).
- **Apache POI** (`org.apache.poi:poi-ooxml`) - writes an Excel report, refreshed every 60 seconds.

## Running
1. Open in IntelliJ, let Maven load the dependencies (JDK 17+).
2. Run `TelnetServer` (port 2323).
3. Connect with a telnet client, e.g. PuTTY: `telnet localhost 2323`.
4. The report appears as `javahoney-report.xlsx` in the project folder.



## Files
- `TelnetServer` - server + pipeline + report scheduler
- `HoneyHandler` - fake login (state machine), captures the attempts
- `LoginAttempt` - one attempt (record)
- `AttemptStore` - shared, thread-safe list
- `PasswordScorer` - wrapper around zxcvbn4j
- `ExcelReport` - writes the list to `.xlsx`
