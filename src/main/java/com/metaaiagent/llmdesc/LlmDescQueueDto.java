package com.metaaiagent.llmdesc;

import java.util.ArrayList;
import java.util.List;

public class LlmDescQueueDto {
    private Long rqstSeq;
    private String rqstNo;
    private String rqstDvCd;
    private String natCd;
    private String targetType;
    private String domainKindCd;
    private String targetId;
    private String targetName;
    private String currentDesc;
    private List<CodeValueDto> codeValues = new ArrayList<CodeValueDto>();
    public Long getRqstSeq() { return rqstSeq; }
    public void setRqstSeq(Long rqstSeq) { this.rqstSeq = rqstSeq; }
    public String getRqstNo() { return rqstNo; }
    public void setRqstNo(String rqstNo) { this.rqstNo = rqstNo; }
    public String getRqstDvCd() { return rqstDvCd; }
    public void setRqstDvCd(String rqstDvCd) { this.rqstDvCd = rqstDvCd; }
    public String getNatCd() { return natCd; }
    public void setNatCd(String natCd) { this.natCd = natCd; }
    public String getTargetType() { return targetType; }
    public void setTargetType(String targetType) { this.targetType = targetType; }
    public String getDomainKindCd() { return domainKindCd; }
    public void setDomainKindCd(String domainKindCd) { this.domainKindCd = domainKindCd; }
    public String getTargetId() { return targetId; }
    public void setTargetId(String targetId) { this.targetId = targetId; }
    public String getTargetName() { return targetName; }
    public void setTargetName(String targetName) { this.targetName = targetName; }
    public String getCurrentDesc() { return currentDesc; }
    public void setCurrentDesc(String currentDesc) { this.currentDesc = currentDesc; }
    public List<CodeValueDto> getCodeValues() { return codeValues; }
    public void setCodeValues(List<CodeValueDto> codeValues) { this.codeValues = codeValues; }
    public boolean isCodeDomain() { return LlmDescConstants.TARGET_TYPE_DOMAIN.equals(targetType) && LlmDescConstants.DOMAIN_KIND_CODE.equals(domainKindCd); }
}
