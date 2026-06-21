package com.spi.agent.mq;

import com.spi.agent.dto.AgentCallbackRequest;
import com.spi.agent.service.AgentCallbackService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Agent结果消息消费者。
 *
 * <p>用于接收Python Agent通过RocketMQ回传的最终执行结果。当前HTTP回调接口仍然保留，
 * MQ结果消息和HTTP回调复用同一套AgentCallbackService落库逻辑，保证幂等处理集中在服务层。</p>
 */
@Component
@RocketMQMessageListener(
        topic = "${agent.rocketmq.result-topic}",
        consumerGroup = "${agent.rocketmq.result-consumer-group}"
)
public class AgentResultConsumer implements RocketMQListener<AgentCallbackRequest> {
    @Autowired
    private AgentCallbackService callbackService;

    /**
     * 消费Agent最终结果消息。
     *
     * @param message Python Agent回传结果
     */
    @Override
    public void onMessage(AgentCallbackRequest message) {
        callbackService.callback(message.taskId(), message);
    }
}
