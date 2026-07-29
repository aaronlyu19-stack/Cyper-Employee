package cn.caijiajia.payment.client.feign.dataphin.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.dataphin.IDataPhinClient;
import cn.caijiajia.payment.client.wrapper.dataphin.*;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.DataphinTaskExecuteStatusEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.dataphin.DataphinAcsClient;
import com.aliyuncs.dataphin.model.v20200830.dataprocess.*;
import com.aliyuncs.exceptions.ClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
public class DataPhinClientImpl implements IDataPhinClient {

    @Autowired
    private DataphinAcsClient dataphinAcsClient;

    public static final String TASK_STATUS_SUCCESS = "SUCCESS";

    private static final String TASK_STATUS_WAIT_RESOURCE = "WAIT_RESOURCE";

    private static final String TASK_STATUS_FAILED = "FAILED";

    private static final String DP_RESPONSE_OK = "OK";

    @Override
    public SubmitDPTaskResponse submitTask(SubmitDPTaskRequest submitDPTaskRequest) {

        ExecTaskRequest execTaskRequest = new ExecTaskRequest();
        execTaskRequest.setSysConnectTimeout(submitDPTaskRequest.getSysConnectTimeout());
        execTaskRequest.setSysReadTimeout(submitDPTaskRequest.getSysReadTimeout());
        execTaskRequest.setProjectId(submitDPTaskRequest.getProjectId());
        execTaskRequest.setOperatorType(submitDPTaskRequest.getDataphinTaskOperatorTypeEnum().getCode());
        execTaskRequest.setCodeBody(submitDPTaskRequest.getExecuteContent());
        JSONObject executeParamJson = submitDPTaskRequest.getExecuteParamJson();
        if (Objects.isNull(executeParamJson)) {
            executeParamJson = new JSONObject();
        }
        execTaskRequest.setParams(executeParamJson.toJSONString());

        ExecTaskResponse execTaskResponse;
        try {
            execTaskResponse = dataphinAcsClient.getAcsResponse(execTaskRequest);
        } catch (ClientException e) {
            log.error("提交dp临时执行任务异常", e);
            throw new CjjServerException(ErrorRspCodeEnum.DP_TEMPORARY_TASK_ERROR.getCode(), ErrorRspCodeEnum.DP_TEMPORARY_TASK_ERROR.getMsg(), e);
        }

        if (Objects.isNull(execTaskResponse)) {
            log.error("dp任务返回结果异常，execTaskResponse=null");
            throw new CjjServerException(ErrorRspCodeEnum.DP_TEMPORARY_TASK_ID_NULL_ERROR.getCode(), ErrorRspCodeEnum.DP_TEMPORARY_TASK_ID_NULL_ERROR.getMsg());
        }
        if (Objects.isNull(execTaskResponse.getData())
                || StringUtils.isBlank(execTaskResponse.getData().getTaskId())) {
            log.warn("dp任务返回结果异常，未包含有效taskId信息:{}", JSON.toJSONString(execTaskResponse));
            throw new CjjServerException(ErrorRspCodeEnum.DP_TEMPORARY_TASK_ID_NULL_ERROR.getCode(), JSON.toJSONString(execTaskResponse));
        }

        SubmitDPTaskResponse submitDPTaskResponse = SubmitDPTaskResponse.builder()
                .taskId(execTaskResponse.getData().getTaskId())
                .build();
        return submitDPTaskResponse;
    }

    @Override
    public QueryDPTaskExecLogResponse queryTaskExecLog(QueryDPTaskExecLogRequest queryDPTaskExecLogRequest) {

        QueryTaskLogRequest queryTaskLogRequest = new QueryTaskLogRequest();
        queryTaskLogRequest.setProjectId(queryDPTaskExecLogRequest.getProjectId());
        queryTaskLogRequest.setTaskId(queryDPTaskExecLogRequest.getTaskId());
        queryTaskLogRequest.setLogOffset(queryDPTaskExecLogRequest.getLogOffset());
        queryTaskLogRequest.setSubTaskId(0);

        QueryTaskLogResponse acsResponse;
        try {
            acsResponse = dataphinAcsClient.getAcsResponse(queryTaskLogRequest);
        } catch (ClientException e) {
            log.error("调用dp查询运行日志异常, projectId:{},taskId:{}", queryDPTaskExecLogRequest.getProjectId(), queryDPTaskExecLogRequest.getTaskId(), e);
            return QueryDPTaskExecLogResponse.builder()
                    .hasNextLog(false)
                    .taskStatus(TASK_STATUS_FAILED)
                    .logContent("调用dp查询运行日志异常")
                    .build();
        }

        QueryDPTaskExecLogResponse queryDPTaskExecLogResponse = acsResponse2QueryDPTaskExecLogResponse(acsResponse);
        return queryDPTaskExecLogResponse;
    }

    @Override
    public QueryDPTaskResultReponse queryTaskResult(QueryDPTaskResultRequest queryDPTaskResultRequest) {
        QueryTaskResultRequest request = new QueryTaskResultRequest();
        Long projectId = queryDPTaskResultRequest.getProjectId();
        request.setProjectId(projectId);
        String taskId = queryDPTaskResultRequest.getTaskId();
        request.setTaskId(taskId);
        request.setSubTaskId(0);

        QueryTaskResultResponse acsResponse;
        try {
            acsResponse = dataphinAcsClient.getAcsResponse(request);
        } catch (Exception e) {
            log.error("调用dp查询任务结果异常,projectId:{},taskId:{}", projectId, taskId, e);
            return QueryDPTaskResultReponse.builder()
                    .dataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.FAILED)
                    .errorMsg("调用dp查询任务结果异常")
                    .taskId(taskId)
                    .build();
        }

        if (Objects.isNull(acsResponse)
                || !DP_RESPONSE_OK.equals(acsResponse.getCode())
                || Objects.isNull(acsResponse.getData())) {
            log.error("调用dp查询任务结果返回结果异常,projectId:{},taskId:{}", projectId, taskId);
            return QueryDPTaskResultReponse.builder()
                    .dataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.FAILED)
                    .errorCode(acsResponse.getCode())
                    .errorMsg("调用dp查询任务结果返回结果异常")
                    .taskId(taskId)
                    .build();
        }
        String executeResult = acsResponse.getData().getResult();
        return QueryDPTaskResultReponse.builder()
                .taskId(taskId)
                .executeResult(executeResult)
                .dataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.SUCCESS)
                .build();
    }

    @Override
    public CloseDPTaskResponse closeTask(CloseDPTaskRequest closeDPTaskRequest) {
        KillTaskRequest request = new KillTaskRequest();
        Long projectId = closeDPTaskRequest.getProjectId();
        request.setProjectId(projectId);
        String taskId = closeDPTaskRequest.getTaskId();
        request.setTaskId(taskId);

        try {
            dataphinAcsClient.getAcsResponse(request);
        } catch (ClientException e) {
            throw new CjjServerException(ErrorRspCodeEnum.DP_KILL_TASK_ERROR.getCode(), String.format(ErrorRspCodeEnum.DP_KILL_TASK_ERROR.getMsg(), projectId, taskId));
        }

        CloseDPTaskResponse closeDPTaskResponse = CloseDPTaskResponse.builder()
                .dataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.SUCCESS)
                .build();
        return closeDPTaskResponse;
    }

    private QueryDPTaskExecLogResponse acsResponse2QueryDPTaskExecLogResponse(QueryTaskLogResponse acsResponse) {
        if (Objects.isNull(acsResponse)
                || !DP_RESPONSE_OK.equals(acsResponse.getCode()) || acsResponse.getData() == null) {
            log.error("调用dp查询运行日志返回数据异常");
            return QueryDPTaskExecLogResponse.builder()
                    .hasNextLog(false)
                    .taskStatus(TASK_STATUS_FAILED)
                    .logContent("调用dp查询运行日志返回数据异常")
                    .build();
        }
        QueryTaskLogResponse.ExecTaskLog log = acsResponse.getData();
        return QueryDPTaskExecLogResponse.builder()
                .taskId(log.getTaskId())
                .hasNextLog(log.getHasNextLog())
                .nextLogOffset(log.getNextLogOffset())
                .taskStatus(log.getTaskStatus())
                .logContent(log.getLogContent())
                .build();
    }
}
