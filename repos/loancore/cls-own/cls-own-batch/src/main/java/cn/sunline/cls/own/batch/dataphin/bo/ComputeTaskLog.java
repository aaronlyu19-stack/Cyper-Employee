package cn.sunline.cls.own.batch.dataphin.bo;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

public class ComputeTaskLog {


    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 是否有下一条数据
     */
    private boolean hasNextLog;

    /**
     * 当前日志的偏移量
     */
    private Integer logOffset;

    /**
     * 下一条日志的偏移量
     */
    private Integer nextLogOffset;

    /**
     * 任务的执行状态
     */
    private String taskStatus;

    /**
     * 日志内容
     */
    private String logContent;

    public ComputeTaskLog(){

    }

    public ComputeTaskLog(Long projectId, boolean hasNextLog, String taskStatus, String logContent){
        this.projectId = projectId;
        this.hasNextLog = hasNextLog;
        this.taskStatus = taskStatus;
        this.logContent = logContent;

    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public boolean isHasNextLog() {
        return hasNextLog;
    }

    public void setHasNextLog(boolean hasNextLog) {
        this.hasNextLog = hasNextLog;
    }

    public Integer getLogOffset() {
        return logOffset;
    }

    public void setLogOffset(Integer logOffset) {
        this.logOffset = logOffset;
    }

    public Integer getNextLogOffset() {
        return nextLogOffset;
    }

    public void setNextLogOffset(Integer nextLogOffset) {
        this.nextLogOffset = nextLogOffset;
    }

    public String getTaskStatus() {
        return taskStatus;
    }

    public void setTaskStatus(String taskStatus) {
        this.taskStatus = taskStatus;
    }

    public String getLogContent() {
        return logContent;
    }

    public void setLogContent(String logContent) {
        this.logContent = logContent;
    }
}
