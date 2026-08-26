# Survey Platform Agent Demo

理赔调查结论生成 Agent 的 Java 服务部分。当前 Demo 按设计文档拆成 Java Spring Boot 业务服务和 Python Agent Runtime 两部分，通过 RocketMQ 解耦。

## Architecture

```mermaid
flowchart LR
    UI[Frontend] --> Java[Spring Boot survey-platform]
    Java --> DB[(MySQL)]
    Java --> Redis[(Redis / Redisson)]
    Java --> MQ[(RocketMQ)]
    MQ --> Py[Python survey-agents]
    Py --> JavaInternal[Java internal APIs]
    Py --> LLM[DeepSeek compatible LLM]
    Py --> JavaCallback[Java callback API]
    JavaCallback --> DB
    JavaCallback --> UI
```

## Implemented Scope

- Java 提交生成任务，保存 `agent_task`，并发送 RocketMQ 消息。
- Java 使用 MyBatis-Plus + MySQL 持久化任务、执行轨迹、OCR 结果、病例结构化结果、证据链和 Review 结果。
- Java 使用 Redisson 分布式锁避免同一调查内容重复提交。
- Java 支持任务取消，取消状态同时写入数据库和 Redis，Python 执行前会检查。
- Java 内部接口增加 `X-Internal-Token` 校验，`agent.internal-token` 为空时关闭。
- Python Agent 完成多节点 Workflow、Pydantic 校验、Review Agent、失败重试、OCR 并发控制和限流。
- 本地基础设施由 `docker-compose.yml` 提供 MySQL、Redis、RocketMQ NameServer 和 Broker。

## Local Infra

```bash
docker compose up -d mysql redis rocketmq-namesrv rocketmq-broker
```

应用配置位于 `src/main/resources/application.yml`。MySQL 用户名和密码按约定留空，实际环境由你填写。

## Java Service

```bash
mvn compile
mvn spring-boot:run
```

主接口：

- `POST /agent/conclusions/tasks` 创建结论生成任务。
- `POST /internal/agent/tasks/{taskId}/cancel` 取消任务。
- `GET /internal/agent/tasks/{taskId}/cancel` 供 Python 查询取消状态。

## Interview Talking Points

这个模块把原来的 OCR + 大模型单次调用升级为 Agent Workflow。Java 负责业务入口、任务状态、MQ 投递、幂等落库和前端通知；Python 负责 OCR、结构化抽取、保单日期比对、结论生成和 Review 质检。AgentState 贯穿影像、OCR 文本、病例字段、保单信息、证据链和 Review 结果，使生成过程可追踪、可审计、可回溯。

工程化上使用 RocketMQ 做异构服务解耦，Redisson 锁防止重复生成，Redis 取消标记支持长任务中断，执行轨迹表记录每个节点输入摘要、输出摘要、耗时、重试次数和错误信息，证据链表保存结论字段与原始 OCR 文本之间的对应关系。
