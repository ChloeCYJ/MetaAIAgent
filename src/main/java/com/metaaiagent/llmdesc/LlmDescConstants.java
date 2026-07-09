package com.metaaiagent.llmdesc;

public final class LlmDescConstants {
    public static final int CLAIM_LIMIT = 1000;
    public static final int LLM_CHUNK_SIZE = 10;
    public static final int CODE_VALUE_SAMPLE_LIMIT = 30;
    public static final int RUNNING_TIMEOUT_MINUTES = 30;
    public static final int MAX_TRY_COUNT = 3;
    public static final String STATUS_READY = "READY";
    public static final String STATUS_RUNNING = "RUNNING";
    public static final String STATUS_DONE = "DONE";
    public static final String STATUS_FAIL = "FAIL";
    public static final String RESULT_SUCCESS = "SUCCESS";
    public static final String TARGET_TYPE_DOMAIN = "DOMAIN";
    public static final String DOMAIN_KIND_CODE = "CODE";
    private LlmDescConstants() { }
}
