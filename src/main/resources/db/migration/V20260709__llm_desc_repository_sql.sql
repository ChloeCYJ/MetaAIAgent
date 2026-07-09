-- Repository SQL templates. Keep transaction control in Service/Batch layer.

-- selectReadyRqstSeq(limit): OFFSET 금지, ix_waq_llm_desc_01 사용
SELECT rqst_seq
  FROM WAQ_LLM_DESC
 WHERE status_cd = 'READY'
 ORDER BY rqst_seq
 LIMIT ?;

-- updateRunning(rqstSeqList): claim 시점 try_cnt + 1
UPDATE WAQ_LLM_DESC
   SET status_cd = 'RUNNING',
       try_cnt = try_cnt + 1,
       upd_dtm = NOW()
 WHERE rqst_seq IN (/* rqstSeqList */)
   AND status_cd = 'READY';

-- WAE UPSERT: WAE는 최신 결과 및 Master 반영 상태만 관리한다.
INSERT INTO WAE_LLM_DESC_RESULT (
    rqst_no, nat_cd, target_type, target_id, target_name,
    description, apply_yn, apply_dtm, apply_error_msg, reg_dtm, upd_dtm
) VALUES (?, ?, ?, ?, ?, ?, 'N', NULL, NULL, NOW(), NOW())
ON DUPLICATE KEY UPDATE
    target_name = VALUES(target_name),
    description = VALUES(description),
    apply_yn = 'N',
    apply_dtm = NULL,
    apply_error_msg = NULL,
    upd_dtm = NOW();

-- timeout recovery
UPDATE WAQ_LLM_DESC
   SET status_cd = 'READY', upd_dtm = NOW()
 WHERE status_cd = 'RUNNING'
   AND upd_dtm < DATE_SUB(NOW(), INTERVAL ? MINUTE)
   AND try_cnt < ?;

UPDATE WAQ_LLM_DESC
   SET status_cd = 'FAIL', error_msg = ?, upd_dtm = NOW()
 WHERE status_cd = 'RUNNING'
   AND upd_dtm < DATE_SUB(NOW(), INTERVAL ? MINUTE)
   AND try_cnt >= ?;

-- CODE domain bulk lookup TODO: 실제 코드 마스터 테이블/컬럼 확정 후 담당자가 보정한다.
-- SELECT dmn_id, code_val, code_nm FROM <code_master> WHERE dmn_id IN (...) ORDER BY dmn_id, code_val LIMIT per domain sample;
