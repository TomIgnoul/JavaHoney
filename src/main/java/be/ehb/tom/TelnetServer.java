package be.ehb.tom;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.*;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TelnetServer {
    static void main(String[] args) throws InterruptedException {
        EventLoopGroup group = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        ScheduledExecutorService reportScheduler = Executors.newSingleThreadScheduledExecutor();
        try {
            AttemptStore store = new AttemptStore();
            PasswordScorer scorer = new PasswordScorer();

            reportScheduler.scheduleAtFixedRate(() -> {
                try {
                    ExcelReport.write(store.getAll(), "javahoney-report.xlsx");
                    System.out.println("Report written: " + store.getAll().size() + " attempts");
                } catch (IOException e) {
                    System.out.println("Could not write report: " + e.getMessage());
                }
            }, 60, 60, TimeUnit.SECONDS);

            ServerBootstrap b = new ServerBootstrap();
            b.group(group)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new LineBasedFrameDecoder(256));
                            ch.pipeline().addLast(new StringDecoder());
                            ch.pipeline().addLast(new StringEncoder());
                            ch.pipeline().addLast(new HoneyHandler(store, scorer));
                        }
                    });
            ChannelFuture f = b.bind(2323).sync();
            System.out.println("JavaHoney listening on port 2323");
            f.channel().closeFuture().sync();
        } finally {
            group.shutdownGracefully();
            reportScheduler.shutdown();
        }
    }
}