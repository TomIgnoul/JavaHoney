package be.ehb.tom;

import com.nulabinc.zxcvbn.Strength;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

public class HoneyHandler extends ChannelInboundHandlerAdapter {

    private enum State { WAITING_USERNAME, WAITING_PASSWORD, DELAY }

    private State state = State.WAITING_USERNAME;
    private String username;
    private final AttemptStore store;
    private final PasswordScorer scorer;
    private static final byte[] WILL_ECHO = { (byte) 255, (byte) 251, 1 };
    private static final byte[] WONT_ECHO = { (byte) 255, (byte) 252, 1 };
    private static final String PROMPT = "srv-web01 login: ";


    public HoneyHandler(AttemptStore store, PasswordScorer scorer) {
        this.store = store;
        this.scorer = scorer;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        System.out.println("NotAHacker arrived ");
        System.out.println("ID: " + ctx.channel().id());
        System.out.println("Remote IP: " + ctx.channel().remoteAddress());
        ctx.writeAndFlush("Ubuntu 22.04.4 LTS\r\n" + PROMPT);

    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.out.println("Error " + cause.getMessage());
        ctx.close();
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        String line = ((String) msg).replaceAll("[^\\x20-\\x7E]", "");
        String ip =  ctx.channel().remoteAddress().toString();



        switch (state ){
            case State.WAITING_USERNAME:
                if (line.isBlank()) {
                    ctx.writeAndFlush((PROMPT));
                    break;
                }
                username = line;
                ctx.writeAndFlush("Password: ");
                ctx.writeAndFlush(Unpooled.wrappedBuffer(WILL_ECHO));
                state = State.WAITING_PASSWORD;
                break;

            case State.WAITING_PASSWORD:
                Strength strength = scorer.measure(line);
                String crackTime = strength.getCrackTimesDisplay().getOnlineNoThrottling10perSecond();
                LoginAttempt loginAttempt = new LoginAttempt(Instant.now(), ip, username, line, strength.getScore(), crackTime );
                store.add(loginAttempt);
                state = State.DELAY;
                //Troubleshoot:
                //System.out.println("Captured: " + loginAttempt);
                ctx.executor().schedule(() -> {
                    ctx.writeAndFlush(Unpooled.wrappedBuffer(WONT_ECHO));
                    ctx.writeAndFlush("\r\n\r\nLogin incorrect\r\n" + PROMPT);
                    state = State.WAITING_USERNAME;
                }, 3, TimeUnit.SECONDS);
                break;

            case DELAY:
                break;

        }
    }
}