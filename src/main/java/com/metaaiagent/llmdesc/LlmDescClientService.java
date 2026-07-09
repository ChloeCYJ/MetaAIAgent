package com.metaaiagent.llmdesc;

import java.util.List;

public interface LlmDescClientService {
    List<LlmDescResultDto> callByChunks(List<LlmDescQueueDto> queueList, int chunkSize);
}
