package com.feng.wsdemo.spring;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * web socket 主处理程序
 */
@Slf4j
@Component
public class MyWsHandler extends AbstractWebSocketHandler {

    private static Map<String, SessionBean> sessionBeanMap;

    private static AtomicInteger clientIdMaker;

    private static StringBuffer stringBuffer;

    static {
        sessionBeanMap = new ConcurrentHashMap<>();
        clientIdMaker = new AtomicInteger(0);
        stringBuffer = new StringBuffer();
    }

    /**
     * 连接建立成功时执行
     *
     * @param session
     * @throws Exception
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        super.afterConnectionEstablished(session);
        SessionBean sessionBean = new SessionBean(session, clientIdMaker.getAndIncrement());
        sessionBeanMap.put(session.getId(), sessionBean);
        log.info(sessionBean.getClientId() + "连接成功");
        stringBuffer.append(sessionBean.getClientId())
                .append("进入了群聊<br/>");
        // 群发通知所有人
        sendMessage(sessionBeanMap);
    }

    /**
     * 接收到消息时执行
     *
     * @param session
     * @param message
     * @throws Exception
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        super.handleTextMessage(session, message);
        log.info(sessionBeanMap.get(session.getId()).getClientId() + ":" + message.getPayload());
        stringBuffer.append(sessionBeanMap.get(session.getId()).getClientId())
                .append(":").append(message.getPayload())
                .append("<br/>");
        sendMessage(sessionBeanMap);
    }

    /**
     * 连接异常时执行
     *
     * @param session
     * @param exception
     * @throws Exception
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        super.handleTransportError(session, exception);
        if (session.isOpen()) {
            session.close();
        }
        sessionBeanMap.remove(session.getId());
    }

    /**
     * 断开连接时执行
     *
     * @param session
     * @param status
     * @throws Exception
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        super.afterConnectionClosed(session, status);
        Integer clientId = sessionBeanMap.get(session.getId()).getClientId();
        sessionBeanMap.remove(session.getId());
        log.info("{}断开连接", clientId);
        stringBuffer.append(clientId)
                .append("退出了群聊<br/>");
        sendMessage(sessionBeanMap);
    }

    /**
     * 创建定时任务，服务器每隔2s发送消息给客户端所有连接的websocket
     */
//    @Scheduled(fixedRate = 2000)
//    public void sendMessage() {
//        sessionBeanMap.forEach((key, value) -> {
//            try {
//                value.getWebSocketSession().sendMessage(new TextMessage("心跳"));
//            } catch (IOException e) {
//                throw new RuntimeException(e);
//            }
//        });
//    }
    public void sendMessage(Map<String, SessionBean> sessionBeanMap) {
        sessionBeanMap.forEach((key, value) -> {
            try {
                value.getWebSocketSession().sendMessage(new TextMessage(stringBuffer.toString()));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }
}
