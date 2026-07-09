package com.metaaiagent.llmdesc;

import java.util.List;
import java.util.Map;

public interface LlmDescRepository {
    List<Long> selectReadyRqstSeq(int limit);
    int updateRunning(List<Long> rqstSeqList);
    List<LlmDescQueueDto> selectQueueByRqstSeq(List<Long> rqstSeqList);
    Map<String, List<CodeValueDto>> selectCodeValuesByDomainIds(List<String> domainIds, int sampleLimit);
    int upsertLlmDescResults(List<LlmDescResultDto> resultList);
    int updateMasterDescriptions(List<LlmDescResultDto> successList);
    int updateQueueDoneFail(List<LlmDescResultDto> resultList);
    int recoverTimeoutRunningToReady(int timeoutMinutes, int maxTryCount);
    int failTimeoutRunning(int timeoutMinutes, int maxTryCount, String errorMessage);
}
