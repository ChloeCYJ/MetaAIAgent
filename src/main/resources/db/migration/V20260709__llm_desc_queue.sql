-- WAQ_LLM_DESC queue structure reference for development environments.
-- 담당자가 운영 DDL과 비교한 뒤 컬럼 위치/인덱스명을 최종 보정한다.
CREATE TABLE IF NOT EXISTS WAQ_LLM_DESC (
    rqst_seq        BIGINT NOT NULL AUTO_INCREMENT COMMENT 'Queue Row 식별자',
    rqst_no         VARCHAR(50) NOT NULL COMMENT '요청번호. 서비스/배치 공용',
    rqst_dv_cd      VARCHAR(20) NOT NULL COMMENT '요청구분: SERVICE, BATCH',
    nat_cd          VARCHAR(10) NOT NULL COMMENT '국가코드',
    target_type     VARCHAR(20) NOT NULL COMMENT '대상구분: WORD, DOMAIN, ITEM',
    domain_kind_cd  VARCHAR(20) NULL COMMENT '도메인유형: NORMAL, CODE. DOMAIN일 때만 사용',
    target_id       VARCHAR(100) NOT NULL COMMENT '대상 ID',
    target_name     VARCHAR(300) NOT NULL COMMENT '대상명',
    current_desc    TEXT NULL COMMENT '현재 설명',
    status_cd       VARCHAR(20) NOT NULL COMMENT '상태: READY, RUNNING, DONE, FAIL',
    try_cnt         INT NOT NULL DEFAULT 0 COMMENT 'LLM 호출 시도 횟수',
    error_msg       TEXT NULL COMMENT '실패 메시지',
    reg_dtm         DATETIME NOT NULL COMMENT '등록일시',
    upd_dtm         DATETIME NOT NULL COMMENT '수정일시',
    PRIMARY KEY (rqst_seq),
    KEY ix_waq_llm_desc_01 (status_cd, rqst_seq),
    KEY ix_waq_llm_desc_02 (rqst_no),
    KEY ix_waq_llm_desc_03 (rqst_dv_cd, rqst_no)
) COMMENT='LLM 설명 생성 요청 Queue';

-- Existing-table migration direction. Apply after checking actual schema.
-- ALTER TABLE WAQ_LLM_DESC
--   ADD COLUMN rqst_dv_cd VARCHAR(20) NOT NULL COMMENT '요청구분: SERVICE, BATCH' AFTER rqst_no,
--   ADD COLUMN domain_kind_cd VARCHAR(20) NULL COMMENT '도메인유형: NORMAL, CODE. DOMAIN일 때만 사용' AFTER target_type;
-- ALTER TABLE WAQ_LLM_DESC DROP COLUMN batch_id;
-- ALTER TABLE WAQ_LLM_DESC DROP COLUMN result_seq;
