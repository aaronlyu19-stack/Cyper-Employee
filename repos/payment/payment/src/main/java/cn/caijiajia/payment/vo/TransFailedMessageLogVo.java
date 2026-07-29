package cn.caijiajia.payment.vo;

import java.util.Date;

public class TransFailedMessageLogVo {

    private Integer id;

    private Integer failedMessageId;

    private String channel;

    private String selfMessageBefore;

    private String channelMessage;

    private String selfMessageAfter;

    private String operator;

    private String operationType;

    private Date createdAt;

    private Date updatedAt;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getFailedMessageId() {
        return failedMessageId;
    }

    public void setFailedMessageId(Integer failedMessageId) {
        this.failedMessageId = failedMessageId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getSelfMessageBefore() {
        return selfMessageBefore;
    }

    public void setSelfMessageBefore(String selfMessageBefore) {
        this.selfMessageBefore = selfMessageBefore;
    }

    public String getChannelMessage() {
        return channelMessage;
    }

    public void setChannelMessage(String channelMessage) {
        this.channelMessage = channelMessage;
    }

    public String getSelfMessageAfter() {
        return selfMessageAfter;
    }

    public void setSelfMessageAfter(String selfMessageAfter) {
        this.selfMessageAfter = selfMessageAfter;
    }

    public String getOperator() {
        return operator;
    }

    public void setOperator(String operator) {
        this.operator = operator;
    }

    public String getOperationType() {
        return operationType;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}