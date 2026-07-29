package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;

import java.util.List;

/**
 * <pre>
 * 借据日志同步任务存储层接口
 * </pre>
 * Created by Claude Code on 2025/12/16.
 */
public interface ILoanLogSyncTaskDao extends IBaseDao {

    /**
     * 保存借据日志同步任务
     *
     * @param loanLogSyncTask 借据日志同步任务对象
     */
    void save(LoanLogSyncTaskDO loanLogSyncTask);

    /**
     * 批量保存借据日志同步任务
     *
     * @param loanLogSyncTaskList 借据日志同步任务列表
     */
    void saveAll(List<LoanLogSyncTaskDO> loanLogSyncTaskList);

    /**
     * 分片查询待处理任务(支持多状态查询和数量限制)
     *
     * @param shardingKey      分片键
     * @param handleStatusList 处理状态列表(如: INIT, RETRY)
     * @param limit            最大查询数量
     * @return 任务列表，按 uid, billNo, shEventId 升序排列
     */
    List<LoanLogSyncTaskDO> findByShardKeyAndStatusWithLimit(int shardingKey, List<String> handleStatusList, int limit);


    /**
     * 查询所有待处理任务(支持多状态查询)
     *
     * @param uid    用户ID
     * @param billNo 账单号
     * @param handleStatusList 处理状态列表(如: INIT, RETRY)
     * @return 待处理任务列表
     */
    List<LoanLogSyncTaskDO> findAllByUidAndBillNo(String uid, String billNo, List<String> handleStatusList);

    /**
     * 根据 adjustId 和 billNo 查询任务（幂等性检查）
     *
     * @param adjustId 变更流水号
     * @param billNo   借据编号
     * @return 任务列表
     */
    List<LoanLogSyncTaskDO> findByAdjustIdAndBillNo(String adjustId, String billNo);
}
