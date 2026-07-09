package com.metaaiagent.llmdesc;

public interface LlmDescTransactionManager {
    void commit();
    void rollback();
}
