package cn.sunline.cls.own.batch.dataphin.impl;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.sunline.cls.base.facility.util.BeanCopyUtil;
import cn.sunline.cls.own.batch.dataphin.DataphinComputeTaskGatewayService;
import cn.sunline.cls.own.batch.dataphin.bo.ComputeTask;
import cn.sunline.cls.own.batch.dataphin.bo.ComputeTaskLog;
import cn.sunline.cls.own.batch.dataphin.enums.ComputeTaskExecuteStatusEnum;
import cn.sunline.cls.own.batch.dataphin.enums.DPResultCodeEnum;
import com.alibaba.fastjson.JSON;
import com.aliyuncs.dataphin.DataphinAcsClient;
import com.aliyuncs.dataphin.model.v20200830.dataprocess.*;
import com.aliyuncs.exceptions.ClientException;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;



/**
 * @author moruihai
 */
@Service
public class DataphinComputeTaskGatewayServiceImpl implements DataphinComputeTaskGatewayService {

    private Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private DataphinAcsClient dataphinAcsClient;

    public static final String TASK_STATUS_SUCCESS = "SUCCESS";

    private static final String TASK_STATUS_WAIT_RESOURCE = "WAIT_RESOURCE";

    private static final String TASK_STATUS_FAILED = "FAILED";

    private static final String DP_RESPONSE_OK = "OK";


    @Override
    public String executeTemporaryTask(ComputeTask computeTask) {
        ExecTaskRequest request = new ExecTaskRequest();
        request.setSysConnectTimeout(1000 * 60 * 5);
        request.setSysReadTimeout(1000 * 60 * 5);
        request.setProjectId(computeTask.getProjectId());
        request.setOperatorType(computeTask.getOperateType().name());
        request.setCodeBody(this.buildCodeBody(computeTask));
        request.setParams(JSON.toJSONString(computeTask.getParams()));
        ExecTaskResponse execTaskResponse = null;
        try {
            execTaskResponse = this.dataphinAcsClient.getAcsResponse(request);
        } catch (ClientException e) {
            throw new CjjClientException(DPResultCodeEnum.TEMPORARY_TASK_ERROR.getCode(), DPResultCodeEnum.TEMPORARY_TASK_ERROR.getMsg(), e);
        }
        if (execTaskResponse == null || execTaskResponse.getData() == null || StringUtils.isBlank(execTaskResponse.getData().getTaskId())) {
            throw new CjjClientException(DPResultCodeEnum.TEMPORARY_TASK_ID_NULL_ERROR.getCode(), DPResultCodeEnum.TEMPORARY_TASK_ID_NULL_ERROR.getMsg());
        }
        return execTaskResponse.getData().getTaskId();
    }


    @Override
    public ComputeTask getTaskResult(Long projectId, String taskId, String taskStatus) {
        ComputeTaskExecuteStatusEnum statusEnum = ComputeTaskExecuteStatusEnum.SUCCESS;
        String errorMsg = "";
        String executeResult = "";
        if (TASK_STATUS_SUCCESS.equals(taskStatus)) {
            // 查询任务结果
            QueryTaskResultRequest request = new QueryTaskResultRequest();
            request.setProjectId(projectId);
            request.setTaskId(taskId);
            request.setSubTaskId(0);
            QueryTaskResultResponse acsResponse = null;
            try {
                acsResponse = this.dataphinAcsClient.getAcsResponse(request);
            } catch (ClientException e) {
                log.error("调用dp查询任务结果异常,projectId:{},taskId:{}", projectId, taskId, e);
                return new ComputeTask(taskId, "调用dp查询任务结果异常", ComputeTaskExecuteStatusEnum.ERROR, null);
            }
            if (acsResponse == null || !DP_RESPONSE_OK.equals(acsResponse.getCode()) || acsResponse.getData() == null) {
                log.error("调用dp查询任务结果返回结果异常,projectId:{},taskId:{}", projectId, taskId);
                return new ComputeTask(taskId, "调用dp查询任务结果返回结果异常", ComputeTaskExecuteStatusEnum.ERROR, null);
            }
            executeResult = acsResponse.getData().getResult();
        }
        if (TASK_STATUS_WAIT_RESOURCE.equals(taskStatus)) {
            statusEnum = ComputeTaskExecuteStatusEnum.ERROR;
            errorMsg = "资源等待中,杀死任务";
        }
        if (TASK_STATUS_FAILED.equals(taskStatus)) {
            statusEnum = ComputeTaskExecuteStatusEnum.ERROR;
            errorMsg = "任务执行失败";
        }
        return new ComputeTask(taskId, errorMsg, statusEnum, executeResult);
    }


    /**
     * 杀死任务
     *
     * @param projectId
     * @param taskId
     * @throws Exception
     */
    @Override
    public void killTask(Long projectId, String taskId) {
        KillTaskRequest request = new KillTaskRequest();
        request.setProjectId(projectId);
        request.setTaskId(taskId);
        try {
            KillTaskResponse acsResponse = this.dataphinAcsClient.getAcsResponse(request);
        } catch (ClientException e) {
            throw new CjjServerException(DPResultCodeEnum.KILL_TASK_ERROR.getCode(), String.format(DPResultCodeEnum.KILL_TASK_ERROR.getMsg(), projectId, taskId));
        }
    }


    @Override
    public ComputeTaskLog getTaskLog(Long projectId, String taskId, Integer logOffset) {
        QueryTaskLogRequest request = new QueryTaskLogRequest();
        request.setProjectId(projectId);
        request.setTaskId(taskId);
        request.setLogOffset(logOffset);
        request.setSubTaskId(0);
        QueryTaskLogResponse acsResponse = null;
        try {
            acsResponse = this.dataphinAcsClient.getAcsResponse(request);
        } catch (ClientException e) {
            log.error("调用dp查询运行日志异常,projectId:{},taskId:{}", projectId, taskId, e);
            return new ComputeTaskLog(projectId, false, TASK_STATUS_FAILED, "调用dp查询运行日志异常");

        }
        if (acsResponse == null || !DP_RESPONSE_OK.equals(acsResponse.getCode()) || acsResponse.getData() == null) {
            log.error("调用dp查询运行日志返回数据异常");
            return new ComputeTaskLog(projectId, false, TASK_STATUS_FAILED, "调用dp查询运行日志返回数据异常");
        }
        QueryTaskLogResponse.ExecTaskLog log = acsResponse.getData();
        return BeanCopyUtil.depthCopy(log, ComputeTaskLog.class);
    }

    private String buildCodeBody(ComputeTask computeTask) {
        return "set odps.job.name=" + computeTask.getExecuteCode() + ";\n" +
                "set odps.job.owner=loancorejob;\n" +
                computeTask.getContent();
    }
}
