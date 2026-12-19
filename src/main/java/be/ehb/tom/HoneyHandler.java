package be.ehb.tom;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

import java.util.concurrent.TimeUnit;

public class HoneyHandler extends ChannelInboundHandlerAdapter {
    private enum State { WAITING_USERNAME, WAITING_PASSWORD }
    private State state = State.WAITING_USERNAME;
    private String username;
    private String password;
    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        System.out.println("NotAHacker arrived ");
        System.out.println("ID: " + ctx.channel().id());
        System.out.println("Remote IP: " + ctx.channel().remoteAddress());
        ctx.writeAndFlush("Login: ");

    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.out.println("Error " + cause.getMessage());
        ctx.close();
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        String line = (String) msg;

        switch (state ){
            case State.WAITING_USERNAME:
                username = line;
                ctx.writeAndFlush("Password: ");
                state = State.WAITING_PASSWORD;
                break;
            case State.WAITING_PASSWORD:
                ctx.executor().schedule(() -> {
                    password = line;
                    ctx.writeAndFlush("Login incorrect\r\nlogin: ");
                    state = State.WAITING_USERNAME;
                }, 3, TimeUnit.SECONDS);

        }
    }
}