CREATE TABLE IF NOT EXISTS agent_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    task_id VARCHAR(64) NOT NULL COMMENT 'Agent task id',
    survey_content_id VARCHAR(64) NOT NULL COMMENT 'Survey content id',
    conclusion_type VARCHAR(32) NOT NULL COMMENT 'Conclusion type',
    biz_type VARCHAR(32) DEFAULT 'CLAIM' COMMENT 'Business type',
    websocket_key VARCHAR(128) DEFAULT NULL COMMENT 'WebSocket key',
    status VARCHAR(32) NOT NULL COMMENT 'INIT/RUNNING/SUCCESS/FAILED/MANUAL_REVIEW/CANCELED',
    retry_count INT DEFAULT 0 COMMENT 'Retry count',
    max_retry_count INT DEFAULT 3 COMMENT 'Max retry count',
    model_code VARCHAR(64) DEFAULT NULL COMMENT 'Model code',
    agent_version VARCHAR(32) DEFAULT NULL COMMENT 'Agent version',
    trace_id VARCHAR(128) DEFAULT NULL COMMENT 'Trace id',
    final_conclusion TEXT COMMENT 'Final conclusion',
    review_score INT DEFAULT NULL COMMENT 'Review score',
    review_passed TINYINT DEFAULT NULL COMMENT 'Review passed flag',
    error_code VARCHAR(64) DEFAULT NULL COMMENT 'Error code',
    error_message TEXT COMMENT 'Error message',
    submit_user_id VARCHAR(64) DEFAULT NULL COMMENT 'Submit user id',
    start_time DATETIME DEFAULT NULL COMMENT 'Start time',
    finish_time DATETIME DEFAULT NULL COMMENT 'Finish time',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    UNIQUE KEY uk_task_id (task_id),
    KEY idx_survey_content_id (survey_content_id),
    KEY idx_status (status),
    KEY idx_create_time (create_time)
) COMMENT='Agent task';

CREATE TABLE IF NOT EXISTS agent_step_trace (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    task_id VARCHAR(64) NOT NULL COMMENT 'Agent task id',
    step_name VARCHAR(100) NOT NULL COMMENT 'Step name',
    step_order INT DEFAULT NULL COMMENT 'Step order',
    status VARCHAR(32) NOT NULL COMMENT 'SUCCESS/FAILED/SKIPPED',
    input_summary TEXT COMMENT 'Input summary',
    output_summary TEXT COMMENT 'Output summary',
    cost_time_ms BIGINT DEFAULT NULL COMMENT 'Step cost time in milliseconds',
    retry_count INT DEFAULT 0 COMMENT 'Step retry count',
    error_code VARCHAR(64) DEFAULT NULL COMMENT 'Error code',
    error_message TEXT COMMENT 'Error message',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    KEY idx_task_id (task_id),
    KEY idx_step_name (step_name),
    KEY idx_create_time (create_time)
) COMMENT='Agent step trace';

CREATE TABLE IF NOT EXISTS agent_ocr_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    task_id VARCHAR(64) NOT NULL COMMENT 'Agent task id',
    survey_content_id VARCHAR(64) NOT NULL COMMENT 'Survey content id',
    image_id VARCHAR(64) NOT NULL COMMENT 'Image id',
    image_name VARCHAR(255) DEFAULT NULL COMMENT 'Image name',
    ocr_text LONGTEXT COMMENT 'OCR text',
    confidence DECIMAL(5,2) DEFAULT NULL COMMENT 'OCR confidence',
    blocks_json LONGTEXT COMMENT 'OCR text blocks JSON',
    status VARCHAR(32) NOT NULL COMMENT 'SUCCESS/LOW_CONFIDENCE/FAILED',
    error_code VARCHAR(64) DEFAULT NULL COMMENT 'OCR error code',
    error_message TEXT COMMENT 'Error message',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    KEY idx_task_id (task_id),
    KEY idx_image_id (image_id)
) COMMENT='Agent OCR result';

CREATE TABLE IF NOT EXISTS agent_medical_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    task_id VARCHAR(64) NOT NULL COMMENT 'Agent task id',
    survey_content_id VARCHAR(64) NOT NULL COMMENT 'Survey content id',
    hospital_name VARCHAR(255) DEFAULT NULL COMMENT 'Hospital name',
    visit_type VARCHAR(32) DEFAULT NULL COMMENT 'Visit type',
    visit_date_start DATE DEFAULT NULL COMMENT 'Visit start date',
    visit_date_end DATE DEFAULT NULL COMMENT 'Visit end date',
    department VARCHAR(255) DEFAULT NULL COMMENT 'Department',
    diagnosis VARCHAR(1000) DEFAULT NULL COMMENT 'Diagnosis',
    chief_complaint VARCHAR(1000) DEFAULT NULL COMMENT 'Chief complaint',
    present_illness TEXT COMMENT 'Present illness',
    past_history TEXT COMMENT 'Past history',
    family_history TEXT COMMENT 'Family history',
    before_or_after_policy VARCHAR(32) DEFAULT NULL COMMENT 'Before or after policy',
    evidence_text TEXT COMMENT 'Evidence text',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    KEY idx_task_id (task_id),
    KEY idx_survey_content_id (survey_content_id),
    KEY idx_hospital_name (hospital_name)
) COMMENT='Agent medical record';

CREATE TABLE IF NOT EXISTS agent_evidence_chain (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    task_id VARCHAR(64) NOT NULL COMMENT 'Agent task id',
    survey_content_id VARCHAR(64) NOT NULL COMMENT 'Survey content id',
    field_name VARCHAR(100) NOT NULL COMMENT 'Field name',
    field_value VARCHAR(1000) DEFAULT NULL COMMENT 'Field value',
    evidence_text TEXT COMMENT 'Evidence text',
    source_image_id VARCHAR(64) DEFAULT NULL COMMENT 'Source image id',
    source_block_id VARCHAR(128) DEFAULT NULL COMMENT 'Source OCR block id',
    source_page_number INT DEFAULT NULL COMMENT 'Source page number',
    bounding_box VARCHAR(255) DEFAULT NULL COMMENT 'Source block coordinates JSON',
    source_record_id BIGINT DEFAULT NULL COMMENT 'Source record id',
    confidence DECIMAL(5,2) DEFAULT NULL COMMENT 'Confidence',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    KEY idx_task_id (task_id),
    KEY idx_field_name (field_name)
) COMMENT='Agent evidence chain';

CREATE TABLE IF NOT EXISTS agent_review_result (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Primary key',
    task_id VARCHAR(64) NOT NULL COMMENT 'Agent task id',
    passed TINYINT NOT NULL COMMENT 'Review passed flag',
    score INT DEFAULT NULL COMMENT 'Review score',
    problems TEXT COMMENT 'Problems JSON array',
    suggestion TEXT COMMENT 'Suggestion',
    raw_response TEXT COMMENT 'Raw review response',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'Create time',
    KEY idx_task_id (task_id)
) COMMENT='Agent review result';
