package com.metaaiagent.llmdesc;

public class LlmDescResultDto {
    private String rqstNo, natCd, targetType, targetId, targetName, description, status, errorMsg;
    public String getRqstNo() { return rqstNo; } public void setRqstNo(String rqstNo) { this.rqstNo = rqstNo; }
    public String getNatCd() { return natCd; } public void setNatCd(String natCd) { this.natCd = natCd; }
    public String getTargetType() { return targetType; } public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getTargetId() { return targetId; } public void setTargetId(String targetId) { this.targetId = targetId; }
    public String getTargetName() { return targetName; } public void setTargetName(String targetName) { this.targetName = targetName; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getErrorMsg() { return errorMsg; } public void setErrorMsg(String errorMsg) { this.errorMsg = errorMsg; }
    public boolean isSuccess() { return LlmDescConstants.RESULT_SUCCESS.equals(status); }
}
