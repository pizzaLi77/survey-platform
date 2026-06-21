package com.spi.agent.service.impl;

import com.spi.agent.service.WebSocketNotifyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * WebSocket通知服务实现。
 *
 * <p>当前Demo只打印日志，后续接入真实WebSocket会话管理后在这里替换推送实现。</p>
 */
@Service
public class WebSocketNotifyServiceImpl implements WebSocketNotifyService {
    private static final Logger log = LoggerFactory.getLogger(WebSocketNotifyServiceImpl.class);

    @Override
    public void notify(String websocketKey, String taskId, String status, String message) {
        log.info("mock websocket push: websocketKey={}, taskId={}, status={}, message={}",
                websocketKey, taskId, status, message);
    }
}
