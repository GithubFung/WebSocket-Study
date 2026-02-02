package com.feng.wsdemo.java;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;


/**
 * 监听websocket地址
 */
@ServerEndpoint("/myWs")
// 被项目扫描并注入
@Component
@Slf4j
public class WsServerEndpoint {

    static Map<String, Session> sessionMap = new ConcurrentHashMap<>();

    /**
     * 连接建立时执行的操作
     *
     * @param session 客户端请求服务器的参数
     */
    @OnOpen
    public void onOpen(Session session) {
        // 保存连接
        sessionMap.put(session.getId(), session);
        log.info("websocket is open");
    }

    /**
     * 接收客户端消息执行的操作
     *
     * @param message 客户端发送的消息
     * @return String
     */
    @OnMessage
    public String onMessage(String message) {
        log.info("websocket receive message:{}", message);
        return "message is received";
    }

    /**
     * 连接关闭时执行的操作
     *
     * @param session 客户端请求服务器的参数
     */
    @OnClose
    public void onClose(Session session) {
        sessionMap.remove(session.getId());
        log.info("websocket is close");
    }

    /**
     * 创建定时任务，服务器每隔2s发送消息给客户端所有连接的websocket
     */
    @Scheduled(fixedRate = 2000)
    public void sendMessage() {
        sessionMap.forEach((key, value) -> {
            try {
                value.getBasicRemote().sendText("websocket heart");
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
