package cn.sunline.cls.own.batch.dataphin;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.cls.own.batch.dataphin.bo.ComputeTask;
import cn.sunline.cls.own.batch.dataphin.bo.ComputeTaskLog;
import cn.sunline.cls.own.batch.dataphin.enums.ComputeTaskExecuteStatusEnum;
import cn.sunline.cls.own.batch.dataphin.enums.ComputeTaskOperatorTypeEnum;
import cn.sunline.cls.own.batch.dataphin.enums.DPResultCodeEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program: featurestorejob-parent
 * @description:
 * @author: moruihai
 * @create: 2023-10-24 20:18
 **/

@Service
public class DataphinTaskGatewayService {
    private Logger log = LoggerFactory.getLogger(getClass());
    @Autowired
    private DataphinComputeTaskGatewayService dwComputeTaskGatewayService;

    public ComputeTask submitComputeTask(Long projectId, String sql){
        // 创建任务
        ComputeTask computeTask = new ComputeTask();
        computeTask.setProjectId(projectId);
        computeTask.setContent(sql);
        computeTask.setOperateType(ComputeTaskOperatorTypeEnum.OneService_SQL);

        // 提交任务到dp
        log.info("提交DP查询,sql:{}:", sql);
        String taskId = dwComputeTaskGatewayService.executeTemporaryTask(computeTask);
        Integer timeout = 1000000000;
        ComputeTask task = getSqlTaskResult(projectId, taskId, timeout);
        if(task == null || ComputeTaskExecuteStatusEnum.ERROR.equals(task.getExecuteStatus())){
            throw new CjjClientException(DPResultCodeEnum.TEMPORARY_TASK_ERROR.getCode(), "提交查询异常");
        }
        return task;

    }

    /**
     * 获取sql任务结果并更新
     *
     * @param projectId
     * @param taskId
     * @param timeout
     */
    private ComputeTask getSqlTaskResult(Long projectId, String taskId, Integer timeout) {
        boolean hasNextLog = true;
        int logOffset = 0;
        ComputeTaskLog computeTaskLog = null;
        ComputeTask task = null;
        long start = System.currentTimeMillis();
        try {
            // 循环查询运行日志
            while (hasNextLog) {
                // 循环开始时间
                long cycleStart = System.currentTimeMillis();
                // 判断循环时间是否大于指定运行时间
                if (cycleStart - start > timeout) {
                    task = new ComputeTask();
                    task.setTaskId(taskId);
                    task.setErrorMsg("查询运行日志超时");
                    task.setExecuteStatus(ComputeTaskExecuteStatusEnum.ERROR);
                    break;
                }
                // 查询运行日志
                computeTaskLog = dwComputeTaskGatewayService.getTaskLog(projectId, taskId, logOffset);
                hasNextLog = computeTaskLog.isHasNextLog();
                logOffset = computeTaskLog.getNextLogOffset();
                if(hasNextLog){
                    Thread.sleep(1000L);
                }
            }
            // 查询任务结果
            if (task == null && computeTaskLog != null) {
                task = dwComputeTaskGatewayService.getTaskResult(projectId, taskId, computeTaskLog.getTaskStatus());
            }
            // kill任务
            dwComputeTaskGatewayService.killTask(projectId, taskId);
        } catch (InterruptedException e) {
            log.error("查询sql任务运行日志线程中断失败,projectId:{},taskId:{}", projectId, taskId, e);
        }
        return task;
    }

}
