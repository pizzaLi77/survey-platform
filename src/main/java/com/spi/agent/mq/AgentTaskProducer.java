package com.spi.agent.mq;

import com.spi.agent.dto.AgentTaskMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Agent任务消息生产者。
 *
 * <p>Java服务创建Agent任务后，将任务消息投递到RocketMQ，由Python Agent服务消费并执行Workflow。</p>
 */
@Component
public class AgentTaskProducer {
    private static final Logger log = LoggerFactory.getLogger(AgentTaskProducer.class);

    @Autowired
    private RocketMQTemplate rocketMQTemplate;

    @Value("${agent.rocketmq.task-topic}")
    private String taskTopic;

    @Value("${agent.rocketmq.task-tag}")
    private String taskTag;

    /**
     * 发送调查结论生成任务消息。
     *
     * @param message Agent任务消息
     */
    public void send(AgentTaskMessage message) {
        String destination = taskTopic + ":" + taskTag;
        rocketMQTemplate.convertAndSend(destination, message);
        log.info("send agent task message success: destination={}, taskId={}, traceId={}",
                destination, message.taskId(), message.traceId());
    }
}
