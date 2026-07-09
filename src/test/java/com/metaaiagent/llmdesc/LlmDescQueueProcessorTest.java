package com.metaaiagent.llmdesc;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class LlmDescQueueProcessorTest {
    @Test
    public void processReadyQueueClaimsByThousandWithoutOffsetAndCommitsPerClaimAndPersist() {
        FakeRepository repository = new FakeRepository(2500);
        FakeLlmService llmService = new FakeLlmService();
        FakeTx tx = new FakeTx();
        LlmDescQueueProcessor processor = new LlmDescQueueProcessor(repository, llmService, tx);

        int processed = processor.processReadyQueue();

        assertEquals(2500, processed);
        assertEquals(3, repository.selectReadyCalls);
        assertEquals(3, repository.updateRunningCalls);
        assertEquals(2500, repository.runningUpdateCount);
        assertEquals(2500, repository.tryIncreaseCount);
        assertEquals(3, llmService.calls);
        assertEquals(Integer.valueOf(10), llmService.chunkSizes.get(0));
        assertEquals(6, tx.commitCount);
        assertEquals(0, tx.rollbackCount);
    }

    @Test
    public void enrichesOnlyCodeDomainsAndDoesNotFailWhenCodeValuesAreEmpty() {
        FakeRepository repository = new FakeRepository(0);
        FakeLlmService llmService = new FakeLlmService();
        LlmDescQueueProcessor processor = new LlmDescQueueProcessor(repository, llmService, new FakeTx());
        List<LlmDescQueueDto> queues = new ArrayList<LlmDescQueueDto>();
        queues.add(queue(1L, "DOMAIN", "CODE", "D1"));
        queues.add(queue(2L, "DOMAIN", "NORMAL", "D2"));
        queues.add(queue(3L, "ITEM", null, "I1"));

        processor.enrichCodeDomainValues(queues);

        assertEquals(Collections.singletonList("D1"), repository.requestedDomainIds);
        assertTrue(queues.get(0).getCodeValues().isEmpty());
        assertTrue(queues.get(1).getCodeValues().isEmpty());
    }

    @Test
    public void persistsSuccessResultsOnlyToWaeAndMasterButUpdatesQueueForFail() {
        FakeRepository repository = new FakeRepository(2);
        repository.failEverySecond = true;
        LlmDescQueueProcessor processor = new LlmDescQueueProcessor(repository, new FakeLlmService(), new FakeTx());

        processor.processReadyQueue();

        assertEquals(1, repository.upsertedSuccessCount);
        assertEquals(1, repository.masterUpdatedSuccessCount);
        assertEquals(2, repository.queueDoneFailUpdatedCount);
    }

    @Test
    public void recoversTimeoutRunningWithConfiguredDefaultsAndCommits() {
        FakeRepository repository = new FakeRepository(0);
        repository.recoveredCount = 7;
        repository.timeoutFailCount = 3;
        FakeTx tx = new FakeTx();
        LlmDescQueueProcessor processor = new LlmDescQueueProcessor(repository, new FakeLlmService(), tx);

        int count = processor.recoverTimeoutRunning();

        assertEquals(10, count);
        assertEquals(30, repository.timeoutMinutes);
        assertEquals(3, repository.maxTryCount);
        assertEquals("Retry count exceeded", repository.timeoutErrorMessage);
        assertEquals(1, tx.commitCount);
    }

    private static LlmDescQueueDto queue(Long seq, String type, String kind, String id) {
        LlmDescQueueDto dto = new LlmDescQueueDto();
        dto.setRqstSeq(seq); dto.setRqstNo("REQ-" + (seq % 2)); dto.setRqstDvCd(seq % 2 == 0 ? "SERVICE" : "BATCH");
        dto.setNatCd("KR"); dto.setTargetType(type); dto.setDomainKindCd(kind); dto.setTargetId(id); dto.setTargetName("name" + seq);
        return dto;
    }

    private static class FakeRepository implements LlmDescRepository {
        final List<LlmDescQueueDto> ready = new ArrayList<LlmDescQueueDto>();
        int selectReadyCalls, updateRunningCalls, runningUpdateCount, tryIncreaseCount, upsertedSuccessCount, masterUpdatedSuccessCount, queueDoneFailUpdatedCount;
        boolean failEverySecond;
        List<String> requestedDomainIds;
        int recoveredCount, timeoutFailCount, timeoutMinutes, maxTryCount;
        String timeoutErrorMessage;
        FakeRepository(int readyCount) { for (long i = 1; i <= readyCount; i++) ready.add(queue(i, "ITEM", null, "ID" + i)); }
        public List<Long> selectReadyRqstSeq(int limit) { selectReadyCalls++; List<Long> ids = new ArrayList<Long>(); for (int i = 0; i < Math.min(limit, ready.size()); i++) ids.add(ready.get(i).getRqstSeq()); return ids; }
        public int updateRunning(List<Long> rqstSeqList) { updateRunningCalls++; runningUpdateCount += rqstSeqList.size(); tryIncreaseCount += rqstSeqList.size(); return rqstSeqList.size(); }
        public List<LlmDescQueueDto> selectQueueByRqstSeq(List<Long> rqstSeqList) { List<LlmDescQueueDto> out = new ArrayList<LlmDescQueueDto>(); for (Long id : rqstSeqList) { for (LlmDescQueueDto q : ready) { if (id.equals(q.getRqstSeq())) { out.add(q); break; } } } ready.subList(0, rqstSeqList.size()).clear(); return out; }
        public Map<String, List<CodeValueDto>> selectCodeValuesByDomainIds(List<String> domainIds, int sampleLimit) { requestedDomainIds = domainIds; return new HashMap<String, List<CodeValueDto>>(); }
        public int upsertLlmDescResults(List<LlmDescResultDto> resultList) { upsertedSuccessCount += resultList.size(); return resultList.size(); }
        public int updateMasterDescriptions(List<LlmDescResultDto> successList) { masterUpdatedSuccessCount += successList.size(); return successList.size(); }
        public int updateQueueDoneFail(List<LlmDescResultDto> resultList) { queueDoneFailUpdatedCount += resultList.size(); return resultList.size(); }
        public int recoverTimeoutRunningToReady(int timeoutMinutes, int maxTryCount) { this.timeoutMinutes = timeoutMinutes; this.maxTryCount = maxTryCount; return recoveredCount; }
        public int failTimeoutRunning(int timeoutMinutes, int maxTryCount, String errorMessage) { this.timeoutErrorMessage = errorMessage; return timeoutFailCount; }
    }

    private static class FakeLlmService implements LlmDescClientService {
        int calls; List<Integer> chunkSizes = new ArrayList<Integer>();
        public List<LlmDescResultDto> callByChunks(List<LlmDescQueueDto> queueList, int chunkSize) { calls++; chunkSizes.add(chunkSize); List<LlmDescResultDto> results = new ArrayList<LlmDescResultDto>(); int i = 0; for (LlmDescQueueDto q : queueList) { LlmDescResultDto r = new LlmDescResultDto(); r.setRqstNo(q.getRqstNo()); r.setNatCd(q.getNatCd()); r.setTargetType(q.getTargetType()); r.setTargetId(q.getTargetId()); r.setTargetName(q.getTargetName()); r.setDescription("desc"); r.setStatus(++i % 2 == 0 ? "FAIL" : "SUCCESS"); r.setErrorMsg(r.isSuccess() ? null : "llm fail"); results.add(r); } return results; }
    }

    private static class FakeTx implements LlmDescTransactionManager {
        int commitCount, rollbackCount;
        public void commit() { commitCount++; }
        public void rollback() { rollbackCount++; }
    }
}
