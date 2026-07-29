package cn.sunline.cls.own.batch.syncloanlog;

import cn.sunline.cls.infrastructure.shared.model.LoanLogSyncTask;

import java.util.List;

/**
 * 账务流水同步
 *
 * @author wangzhicheng
 **/
public interface LoanLogSyncService {

    /**
     * 查询同步任务
     *
     * @param status 状态
     * @param limit 查询数量
     * @param shardingTotal 分片总数
     * @param shardingItem 分片序号
     * @return 同步任务
     */
    List<LoanLogSyncTask> findSyncTask(List<String> status,
                                 Integer limit,
                                 Integer shardingTotal,
                                 Integer shardingItem
    );

    /**
     * 处理同步任务
     *
     * @param task 同步任务
     */
    void handleSyncTasks(LoanLogSyncTask task);
}
