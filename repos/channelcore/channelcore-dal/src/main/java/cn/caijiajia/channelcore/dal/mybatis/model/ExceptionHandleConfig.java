package cn.caijiajia.channelcore.dal.mybatis.model;

import java.util.Date;

public class ExceptionHandleConfig {
    private Long id;

    private String channel;

    private String interfaceCode;

    private Boolean configDefault;

    private String errorCodes;

    private String errorCodeValue;

    private String errorCodePath;

    private String errorMessageValue;

    private String errorMessagePath;

    private String extInfo;

    private Date createdAt;

    private String createBy;

    private Date updatedAt;

    private String updateBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getInterfaceCode() {
        return interfaceCode;
    }

    public void setInterfaceCode(String interfaceCode) {
        this.interfaceCode = interfaceCode;
    }

    public Boolean getConfigDefault() {
        return configDefault;
    }

    public void setConfigDefault(Boolean configDefault) {
        this.configDefault = configDefault;
    }

    public String getErrorCodes() {
        return errorCodes;
    }

    public void setErrorCodes(String errorCodes) {
        this.errorCodes = errorCodes;
    }

    public String getErrorCodeValue() {
        return errorCodeValue;
    }

    public void setErrorCodeValue(String errorCodeValue) {
        this.errorCodeValue = errorCodeValue;
    }

    public String getErrorCodePath() {
        return errorCodePath;
    }

    public void setErrorCodePath(String errorCodePath) {
        this.errorCodePath = errorCodePath;
    }

    public String getErrorMessageValue() {
        return errorMessageValue;
    }

    public void setErrorMessageValue(String errorMessageValue) {
        this.errorMessageValue = errorMessageValue;
    }

    public String getErrorMessagePath() {
        return errorMessagePath;
    }

    public void setErrorMessagePath(String errorMessagePath) {
        this.errorMessagePath = errorMessagePath;
    }

    public String getExtInfo() {
        return extInfo;
    }

    public void setExtInfo(String extInfo) {
        this.extInfo = extInfo;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getCreateBy() {
        return createBy;
    }

    public void setCreateBy(String createBy) {
        this.createBy = createBy;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getUpdateBy() {
        return updateBy;
    }

    public void setUpdateBy(String updateBy) {
        this.updateBy = updateBy;
    }
}