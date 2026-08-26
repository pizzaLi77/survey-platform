package com.spi.agent.service.impl;

import com.spi.agent.dto.AgentCallbackRequest;
import com.spi.agent.dto.EvidenceItemDto;
import com.spi.agent.dto.MedicalRecordDto;
import com.spi.agent.dto.OcrResultDto;
import com.spi.agent.dto.AgentStepTraceRequest;
import com.spi.agent.dto.ReviewResultDto;
import com.spi.agent.entity.AgentEvidenceChain;
import com.spi.agent.entity.AgentMedicalRecord;
import com.spi.agent.entity.AgentOcrResult;
import com.spi.agent.entity.AgentReviewResult;
import com.spi.agent.entity.AgentStepTrace;
import com.spi.agent.entity.AgentTask;
import com.spi.agent.entity.AgentTaskStatus;
import com.spi.agent.mapper.AgentEvidenceChainMapper;
import com.spi.agent.mapper.AgentMedicalRecordMapper;
import com.spi.agent.mapper.AgentOcrResultMapper;
import com.spi.agent.mapper.AgentReviewResultMapper;
import com.spi.agent.mapper.AgentStepTraceMapper;
import com.spi.agent.service.AgentCallbackService;
import com.spi.agent.service.AgentTaskService;
import com.spi.agent.service.WebSocketNotifyService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Agent 回调服务实现类。
 *
 * <p>负责接收 Python Agent 的节点轨迹和最终回调，并把生成结果拆分保存到任务表和明细表。</p>
 */
@Service
public class AgentCallbackServiceImpl implements AgentCallbackService {
    /**
     * 生成成功后推送给前端的提示文案。
     */
    private static final String SUCCESS_MESSAGE = "\u8c03\u67e5\u7ed3\u8bba\u751f\u6210\u6210\u529f";

    /**
     * 表示任务已经结束的状态集合，命中后需要写入 finishTime。
     */
    private static final Set<String> FINISH_STATUS = Set.of(
            AgentTaskStatus.SUCCESS.getCode(),
            AgentTaskStatus.FAILED.getCode(),
            AgentTaskStatus.MANUAL_REVIEW.getCode(),
            AgentTaskStatus.CANCELED.getCode()
    );

    @Autowired
    private AgentTaskService taskService;

    @Autowired
    private AgentStepTraceMapper stepTraceMapper;

    @Autowired
    private AgentOcrResultMapper ocrResultMapper;

    @Autowired
    private AgentMedicalRecordMapper medicalRecordMapper;

    @Autowired
    private AgentEvidenceChainMapper evidenceChainMapper;

    @Autowired
    private AgentReviewResultMapper reviewResultMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WebSocketNotifyService notifyService;

    /**
     * 记录 Python Agent 单个 Workflow 节点的执行轨迹。
     *
     * @param taskId Agent 任务 ID
     * @param request 节点执行轨迹请求
     */
    @Override
    public void recordStep(String taskId, AgentStepTraceRequest request) {
        taskService.getByTaskIdRequired(taskId);

        AgentStepTrace trace = new AgentStepTrace();
        trace.setTaskId(taskId);
        trace.setStepName(request.stepName());
        trace.setStatus(request.status());
        trace.setInputSummary(request.inputSummary());
        trace.setOutputSummary(request.outputSummary());
        trace.setCostTimeMs(request.costTimeMs());
        trace.setRetryCount(request.retryCount());
        trace.setErrorMessage(request.errorMessage());
        trace.setCreateTime(LocalDateTime.now());
        stepTraceMapper.insert(trace);
    }

    /**
     * 处理 Python Agent 最终回调。
     *
     * <p>该方法会更新 agent_task 主表，并保存 OCR、病例、证据链和 Review 明细。
     * 对重复成功回调做幂等处理，避免重复覆盖已完成任务。</p>
     *
     * @param taskId Agent 任务 ID
     * @param request 最终回调请求
     */
    @Override
    public void callback(String taskId, AgentCallbackRequest request) {
        AgentTask task = taskService.getByTaskIdRequired(taskId);
        if (AgentTaskStatus.SUCCESS.getCode().equals(task.getStatus())
                && AgentTaskStatus.SUCCESS.getCode().equals(request.status())) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        task.setStatus(request.status());
        task.setFinalConclusion(request.finalConclusion());
        task.setErrorMessage(request.errorMessage());
        task.setUpdateTime(now);
        if (FINISH_STATUS.contains(request.status())) {
            task.setFinishTime(now);
        }
        if (request.reviewResult() != null) {
            task.setReviewPassed(request.reviewResult().passed());
            task.setReviewScore(request.reviewResult().score());
        }
        taskService.updateById(task);
        saveDetails(task, request, now);

        String message = AgentTaskStatus.SUCCESS.getCode().equals(request.status())
                ? SUCCESS_MESSAGE
                : request.errorMessage();
        notifyService.notify(task.getWebsocketKey(), task.getTaskId(), task.getStatus(), message);
    }

    /**
     * 保存 Python Agent 回调的所有明细数据。
     *
     * <p>同一个 taskId 的明细先删除再插入，保证 Python 重试回调时明细数据与最后一次结果一致。</p>
     *
     * @param task 当前任务实体
     * @param request 最终回调请求
     * @param now 当前处理时间
     */
    private void saveDetails(AgentTask task, AgentCallbackRequest request, LocalDateTime now) {
        String taskId = task.getTaskId();
        deleteDetails(taskId);
        if (request.ocrResults() != null) {
            for (OcrResultDto item : request.ocrResults()) {
                AgentOcrResult entity = new AgentOcrResult();
                entity.setTaskId(taskId);
                entity.setSurveyContentId(task.getSurveyContentId());
                entity.setImageId(item.imageId());
                entity.setImageName(item.imageName());
                entity.setOcrText(item.ocrText());
                entity.setConfidence(toBigDecimal(item.confidence()));
                entity.setBlocksJson(item.blocks() == null ? null : toJson(item.blocks()));
                entity.setStatus(item.status() == null ? "SUCCESS" : item.status());
                entity.setErrorCode(item.errorCode());
                entity.setErrorMessage(item.errorMessage());
                entity.setCreateTime(now);
                ocrResultMapper.insert(entity);
            }
        }
        if (request.medicalRecords() != null) {
            for (MedicalRecordDto item : request.medicalRecords()) {
                AgentMedicalRecord entity = new AgentMedicalRecord();
                entity.setTaskId(taskId);
                entity.setSurveyContentId(task.getSurveyContentId());
                entity.setHospitalName(item.hospitalName());
                entity.setVisitType(item.visitType());
                entity.setVisitDateStart(toLocalDate(item.visitDateStart()));
                entity.setVisitDateEnd(toLocalDate(item.visitDateEnd()));
                entity.setDepartment(item.department());
                entity.setDiagnosis(item.diagnosis());
                entity.setChiefComplaint(item.chiefComplaint());
                entity.setPresentIllness(item.presentIllness());
                entity.setPastHistory(item.pastHistory());
                entity.setFamilyHistory(item.familyHistory());
                entity.setBeforeOrAfterPolicy(item.beforeOrAfterPolicy());
                entity.setEvidenceText(item.evidenceText());
                entity.setCreateTime(now);
                medicalRecordMapper.insert(entity);
            }
        }
        if (request.evidenceList() != null) {
            for (EvidenceItemDto item : request.evidenceList()) {
                AgentEvidenceChain entity = new AgentEvidenceChain();
                entity.setTaskId(taskId);
                entity.setSurveyContentId(task.getSurveyContentId());
                entity.setFieldName(item.fieldName());
                entity.setFieldValue(item.fieldValue());
                entity.setEvidenceText(item.evidenceText());
                entity.setSourceImageId(item.sourceImageId());
                entity.setSourceBlockId(item.sourceBlockId());
                entity.setSourcePageNumber(item.sourcePageNumber());
                entity.setBoundingBox(item.boundingBox() == null ? null : toJson(item.boundingBox()));
                entity.setConfidence(toBigDecimal(item.confidence()));
                entity.setCreateTime(now);
                evidenceChainMapper.insert(entity);
            }
        }
        if (request.reviewResult() != null) {
            ReviewResultDto item = request.reviewResult();
            AgentReviewResult entity = new AgentReviewResult();
            entity.setTaskId(taskId);
            entity.setPassed(Boolean.TRUE.equals(item.passed()));
            entity.setScore(item.score());
            entity.setProblems(toJson(item.problems()));
            entity.setSuggestion(item.suggestion());
            entity.setRawResponse(toJson(item));
            entity.setCreateTime(now);
            reviewResultMapper.insert(entity);
        }
    }

    /**
     * 删除指定任务旧的回调明细。
     *
     * @param taskId Agent 任务 ID
     */
    private void deleteDetails(String taskId) {
        ocrResultMapper.delete(new LambdaQueryWrapper<AgentOcrResult>().eq(AgentOcrResult::getTaskId, taskId));
        medicalRecordMapper.delete(new LambdaQueryWrapper<AgentMedicalRecord>().eq(AgentMedicalRecord::getTaskId, taskId));
        evidenceChainMapper.delete(new LambdaQueryWrapper<AgentEvidenceChain>().eq(AgentEvidenceChain::getTaskId, taskId));
        reviewResultMapper.delete(new LambdaQueryWrapper<AgentReviewResult>().eq(AgentReviewResult::getTaskId, taskId));
    }

    /**
     * 将 Python 传入的 Double 置信度转换为数据库使用的 BigDecimal。
     *
     * @param value Python 回调中的置信度
     * @return BigDecimal 置信度，入参为空时返回 null
     */
    private BigDecimal toBigDecimal(Double value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    /**
     * 将 yyyy-MM-dd 格式日期字符串转换为 LocalDate。
     *
     * @param value 日期字符串
     * @return LocalDate 日期，入参为空时返回 null
     */
    private LocalDate toLocalDate(String value) {
        return value == null || value.isBlank() ? null : LocalDate.parse(value);
    }

    /**
     * 将对象序列化为 JSON 字符串。
     *
     * @param value 待序列化对象
     * @return JSON 字符串
     */
    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to serialize review result", e);
        }
    }
}
