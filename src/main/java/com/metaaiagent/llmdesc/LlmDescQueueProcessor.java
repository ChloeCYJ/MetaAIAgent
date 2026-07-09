package com.metaaiagent.llmdesc;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LlmDescQueueProcessor {
    private final LlmDescRepository repository;
    private final LlmDescClientService llmService;
    private final LlmDescTransactionManager transactionManager;
    private final int claimLimit;
    private final int llmChunkSize;
    private final int codeValueSampleLimit;

    public LlmDescQueueProcessor(LlmDescRepository repository, LlmDescClientService llmService, LlmDescTransactionManager transactionManager) {
        this(repository, llmService, transactionManager, LlmDescConstants.CLAIM_LIMIT, LlmDescConstants.LLM_CHUNK_SIZE, LlmDescConstants.CODE_VALUE_SAMPLE_LIMIT);
    }

    public LlmDescQueueProcessor(LlmDescRepository repository, LlmDescClientService llmService, LlmDescTransactionManager transactionManager,
                                 int claimLimit, int llmChunkSize, int codeValueSampleLimit) {
        this.repository = repository;
        this.llmService = llmService;
        this.transactionManager = transactionManager;
        this.claimLimit = claimLimit;
        this.llmChunkSize = llmChunkSize;
        this.codeValueSampleLimit = codeValueSampleLimit;
    }

    public int recoverTimeoutRunning() {
        int readyCount = repository.recoverTimeoutRunningToReady(LlmDescConstants.RUNNING_TIMEOUT_MINUTES, LlmDescConstants.MAX_TRY_COUNT);
        int failCount = repository.failTimeoutRunning(LlmDescConstants.RUNNING_TIMEOUT_MINUTES, LlmDescConstants.MAX_TRY_COUNT, "Retry count exceeded");
        transactionManager.commit();
        return readyCount + failCount;
    }

    public int processReadyQueue() {
        int processedCount = 0;
        while (true) {
            List<Long> rqstSeqList = repository.selectReadyRqstSeq(claimLimit);
            if (rqstSeqList == null || rqstSeqList.isEmpty()) {
                break;
            }
            repository.updateRunning(rqstSeqList);
            transactionManager.commit();

            try {
                List<LlmDescQueueDto> queueList = repository.selectQueueByRqstSeq(rqstSeqList);
                enrichCodeDomainValues(queueList);
                List<LlmDescResultDto> resultList = llmService.callByChunks(queueList, llmChunkSize);
                persistResults(resultList);
                transactionManager.commit();
                processedCount += queueList.size();
            } catch (RuntimeException ex) {
                transactionManager.rollback();
                throw ex;
            }
        }
        return processedCount;
    }

    private void persistResults(List<LlmDescResultDto> resultList) {
        if (resultList == null || resultList.isEmpty()) {
            return;
        }
        repository.upsertLlmDescResults(successOnly(resultList));
        repository.updateMasterDescriptions(successOnly(resultList));
        repository.updateQueueDoneFail(resultList);
    }

    private List<LlmDescResultDto> successOnly(List<LlmDescResultDto> resultList) {
        List<LlmDescResultDto> successList = new ArrayList<LlmDescResultDto>();
        for (LlmDescResultDto result : resultList) {
            if (result != null && result.isSuccess()) {
                successList.add(result);
            }
        }
        return successList;
    }

    void enrichCodeDomainValues(List<LlmDescQueueDto> queueList) {
        if (queueList == null || queueList.isEmpty()) {
            return;
        }
        Set<String> domainIds = new LinkedHashSet<String>();
        for (LlmDescQueueDto queue : queueList) {
            if (queue != null && queue.isCodeDomain()) {
                domainIds.add(queue.getTargetId());
            }
        }
        if (domainIds.isEmpty()) {
            return;
        }
        Map<String, List<CodeValueDto>> codeValueMap = repository.selectCodeValuesByDomainIds(new ArrayList<String>(domainIds), codeValueSampleLimit);
        if (codeValueMap == null || codeValueMap.isEmpty()) {
            return;
        }
        for (LlmDescQueueDto queue : queueList) {
            if (queue != null && queue.isCodeDomain()) {
                List<CodeValueDto> values = codeValueMap.get(queue.getTargetId());
                if (values != null) {
                    queue.setCodeValues(values);
                }
            }
        }
    }
}
