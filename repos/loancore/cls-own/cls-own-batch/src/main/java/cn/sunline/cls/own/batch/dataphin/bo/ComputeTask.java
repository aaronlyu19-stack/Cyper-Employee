package cn.sunline.cls.own.batch.dataphin.bo;


import cn.sunline.cls.own.batch.dataphin.enums.ComputeTaskExecuteStatusEnum;
import cn.sunline.cls.own.batch.dataphin.enums.ComputeTaskOperatorTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.TypeReference;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;

public class ComputeTask {

    /**
     * 数据库主健
     */
    private Long id;

    /**
     * 执行code
     */
    private String executeCode;

    private String executeType;

    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 任务id
     */
    private String taskId;

    /**
     * 特征组code
     */
    private String groupCode;

    /**
     * 特征逻辑版本
     */
    private Integer logicVersion;

    /**
     * 内容
     */
    private String content;

    /**
     * 任务类型
     */
    private ComputeTaskOperatorTypeEnum operateType;

    /**
     * 执行状态
     */
    private ComputeTaskExecuteStatusEnum executeStatus;

    /**
     * 错误描述
     */
    private String errorMsg;

    /**
     * 任务入参
     */
    private Map<String,Object> params;

    /**
     * 任务执行结果
     */
    private String executeResult;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新人
     */
    private String updatedBy;

    /**
     * 更新时间
     */
    private Date updatedAt;


    /**
     * 获取查询sql任务的执行结果中的字段
     * @return
     */
    public List<String> getFieldNameList(){
        if(StringUtils.isBlank(this.executeResult)){
            return Lists.newArrayList();
        }
        JSONArray jsonArray = JSON.parseArray(this.executeResult);
        if(CollectionUtils.isEmpty(jsonArray)){
            return Lists.newArrayList();
        }
        return JSON.parseObject(jsonArray.get(0).toString(),new TypeReference<List<String>>(){});
    }


    /**
     * 获取查询sql任务的执行结果中的字段
     * @return
     */
    public List<List<String>> getFieldValuesList(){
        if(StringUtils.isBlank(this.executeResult)){
            return Lists.newArrayList();
        }
        JSONArray jsonArray = JSON.parseArray(this.executeResult);
        if(CollectionUtils.isEmpty(jsonArray)){
            return Lists.newArrayList();
        }
        // 移除第一个字段列表
        jsonArray.remove(0);
        return JSON.parseObject(jsonArray.toJSONString(),new TypeReference<List<List<String>>>(){});
    }

    public ComputeTask(){}

    public ComputeTask(String taskId, String errorMsg, ComputeTaskExecuteStatusEnum executeStatus, String executeResult){
        this.taskId = taskId;
        this.errorMsg = errorMsg;
        this.executeStatus = executeStatus;
        this.executeResult = executeResult;

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getExecuteCode() {
        return executeCode;
    }

    public void setExecuteCode(String executeCode) {
        this.executeCode = executeCode;
    }

    public String getExecuteType() {
        return executeType;
    }

    public void setExecuteType(String executeType) {
        this.executeType = executeType;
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

    public String getGroupCode() {
        return groupCode;
    }

    public void setGroupCode(String groupCode) {
        this.groupCode = groupCode;
    }

    public Integer getLogicVersion() {
        return logicVersion;
    }

    public void setLogicVersion(Integer logicVersion) {
        this.logicVersion = logicVersion;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public ComputeTaskOperatorTypeEnum getOperateType() {
        return operateType;
    }

    public void setOperateType(ComputeTaskOperatorTypeEnum operateType) {
        this.operateType = operateType;
    }

    public ComputeTaskExecuteStatusEnum getExecuteStatus() {
        return executeStatus;
    }

    public void setExecuteStatus(ComputeTaskExecuteStatusEnum executeStatus) {
        this.executeStatus = executeStatus;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params;
    }

    public String getExecuteResult() {
        return executeResult;
    }

    public void setExecuteResult(String executeResult) {
        this.executeResult = executeResult;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
