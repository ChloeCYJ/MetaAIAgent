package com.metaaiagent.llmdesc;

public class CodeValueDto {
    private String domainId;
    private String codeValue;
    private String codeName;
    public CodeValueDto() { }
    public CodeValueDto(String domainId, String codeValue, String codeName) { this.domainId = domainId; this.codeValue = codeValue; this.codeName = codeName; }
    public String getDomainId() { return domainId; }
    public void setDomainId(String domainId) { this.domainId = domainId; }
    public String getCodeValue() { return codeValue; }
    public void setCodeValue(String codeValue) { this.codeValue = codeValue; }
    public String getCodeName() { return codeName; }
    public void setCodeName(String codeName) { this.codeName = codeName; }
}
