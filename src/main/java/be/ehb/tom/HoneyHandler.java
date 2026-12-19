package be.ehb.tom;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;

public class HoneyHandler extends ChannelInboundHandlerAdapter {
    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        System.out.println("ID: " + ctx.channel().id());
        System.out.println("Remote IP: " + ctx.channel().remoteAddress());
        System.out.println("Welcome, NotAHacker");
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.out.println("Error " + cause.getMessage());
        ctx.close();
    }
}