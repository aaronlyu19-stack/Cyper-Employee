package cn.sunline.cls.own.batch.dataphin;


import cn.sunline.cls.own.batch.dataphin.bo.ComputeTask;
import cn.sunline.cls.own.batch.dataphin.bo.ComputeTaskLog;

public interface DataphinComputeTaskGatewayService {

    /**
     * 执行临时任务
     * @param computeTask
     * @return taskId
     */
    String executeTemporaryTask(ComputeTask computeTask);

    /**
     * 根据运行日志查询运行结果
     * @param projectId
     * @param taskId
     * @param taskStatus
     * @return
     */
    ComputeTask getTaskResult(Long projectId, String taskId, String taskStatus);


    /**
     * 杀死任务
     * @param projectId
     * @param taskId
     */
    void killTask(Long projectId, String taskId);


    /**
     * 查询任务日志
     * @param projectId
     * @param taskId
     * @param logOffset
     * @return
     */
    ComputeTaskLog getTaskLog(Long projectId, String taskId, Integer logOffset);
}
