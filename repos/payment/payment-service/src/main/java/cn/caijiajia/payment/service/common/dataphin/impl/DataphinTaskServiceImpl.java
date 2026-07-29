package cn.caijiajia.payment.service.common.dataphin.impl;

import cn.caijiajia.payment.client.feign.dataphin.IDataPhinClient;
import cn.caijiajia.payment.client.wrapper.dataphin.CloseDPTaskRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskExecLogRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskExecLogResponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskResultReponse;
import cn.caijiajia.payment.client.wrapper.dataphin.QueryDPTaskResultRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.SubmitDPTaskRequest;
import cn.caijiajia.payment.client.wrapper.dataphin.SubmitDPTaskResponse;
import cn.caijiajia.payment.common.enums.DataphinTaskExecuteStatusEnum;
import cn.caijiajia.payment.common.enums.DataphinTaskOperatorTypeEnum;
import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskInput;
import cn.caijiajia.payment.domain.bo.common.dataphin.ExecDataPhinTaskOutput;
import cn.caijiajia.payment.service.common.dataphin.IDataphinTaskService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
public class DataphinTaskServiceImpl implements IDataphinTaskService {

    @Autowired
    private IDataPhinClient dataPhinClient;

    @Override
    public ExecDataPhinTaskOutput execDataphinTask(ExecDataPhinTaskInput execDataPhinTaskInput) {
        // 创建任务
        SubmitDPTaskRequest submitDPTaskRequest = map2SubmitDPTaskRequest(execDataPhinTaskInput);

        // 提交
        SubmitDPTaskResponse submitDPTaskResponse = dataPhinClient.submitTask(submitDPTaskRequest);

        // 查询执行结果
        long startTime = System.currentTimeMillis();
        ExecDataPhinTaskOutput execDataPhinTaskOutput = getSqlTaskResult(execDataPhinTaskInput.getProjectId(), submitDPTaskResponse.getTaskId());
        long endTime = System.currentTimeMillis();
        log.info("QueryAccountTransInfoHandler execDataphinTask interval={}", endTime - startTime);

        return execDataPhinTaskOutput;
    }

    /**
     * 获取sql任务结果并更新
     *
     * @param projectId 项目id
     * @param taskId    任务id
     */
    private ExecDataPhinTaskOutput getSqlTaskResult(Long projectId, String taskId) {
        boolean hasNextLog = true;
        int logOffset = 0;
        QueryDPTaskExecLogResponse queryDPTaskExecLogResponse = null;
        long start = System.currentTimeMillis();
        try {
            // 循环查询运行日志
            while (hasNextLog) {
                // 循环开始时间
                long cycleStart = System.currentTimeMillis();
                // 判断循环时间是否大于指定运行时间：默认10分钟
                if (cycleStart - start > 600000) {
                    return ExecDataPhinTaskOutput.builder()
                            .taskId(taskId)
                            .errorMsg("查询运行日志超时")
                            .dataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.FAILED)
                            .build();
                }

                // 查询运行日志
                QueryDPTaskExecLogRequest queryDPTaskExecLogRequest = QueryDPTaskExecLogRequest.builder()
                        .projectId(projectId)
                        .taskId(taskId)
                        .logOffset(logOffset)
                        .build();
                queryDPTaskExecLogResponse = dataPhinClient.queryTaskExecLog(queryDPTaskExecLogRequest);
                hasNextLog = queryDPTaskExecLogResponse.isHasNextLog();
                logOffset = queryDPTaskExecLogResponse.getNextLogOffset();
                if (hasNextLog) {
                    Thread.sleep(1000L);
                }
            }

            // 查询任务结果
            if (!Objects.isNull(queryDPTaskExecLogResponse)) {
                QueryDPTaskResultRequest queryDPTaskResultRequest = QueryDPTaskResultRequest.builder()
                        .projectId(projectId)
                        .taskId(taskId)
                        .build();
                QueryDPTaskResultReponse queryDPTaskResultReponse = dataPhinClient.queryTaskResult(queryDPTaskResultRequest);
                return ExecDataPhinTaskOutput.builder()
                        .result(queryDPTaskResultReponse.getExecuteResult())
                        .dataphinTaskExecuteStatusEnum(queryDPTaskResultReponse.getDataphinTaskExecuteStatusEnum())
                        .build();
            }

            // kill任务
            CloseDPTaskRequest closeDPTaskRequest = CloseDPTaskRequest.builder()
                    .projectId(projectId)
                    .taskId(taskId)
                    .build();
            dataPhinClient.closeTask(closeDPTaskRequest);
        } catch (Exception e) {
            log.error("查询sql任务运行日志线程中断失败,projectId:{},taskId:{}", projectId, taskId, e);
        }

        return ExecDataPhinTaskOutput.builder()
                .taskId(taskId)
                .errorMsg("运行异常")
                .dataphinTaskExecuteStatusEnum(DataphinTaskExecuteStatusEnum.FAILED)
                .build();
    }

    private SubmitDPTaskRequest map2SubmitDPTaskRequest(ExecDataPhinTaskInput execDataPhinTaskInput) {

        SubmitDPTaskRequest submitDPTaskRequest = SubmitDPTaskRequest.builder()
                .projectId(execDataPhinTaskInput.getProjectId())
                .sysConnectTimeout(1000 * 60 * 5)
                .sysReadTimeout(1000 * 60 * 5)
                .dataphinTaskOperatorTypeEnum(DataphinTaskOperatorTypeEnum.ONE_SERVICE_SQL)
                .executeContent(execDataPhinTaskInput.getSql())
                .executeParamJson(execDataPhinTaskInput.getExecuteParamJson())
                .build();

        return submitDPTaskRequest;
    }
}
