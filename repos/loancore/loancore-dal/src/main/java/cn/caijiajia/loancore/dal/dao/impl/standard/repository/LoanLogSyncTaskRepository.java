package cn.caijiajia.loancore.dal.dao.impl.standard.repository;

import cn.caijiajia.loancore.dal.common.repository.BaseRepository;
import cn.caijiajia.loancore.dal.dao.impl.standard.entity.LoanLogSyncTaskEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <pre>
 * 借据日志同步任务Repository接口
 * </pre>
 * Created by Claude Code on 2025/12/16.
 */
@Repository
public interface LoanLogSyncTaskRepository extends BaseRepository<LoanLogSyncTaskEntity, Long> {

    /**
     * 分片查询待处理任务(支持多状态查询和数量限制)
     *
     * @param shardingKey      分片键（0-9）
     * @param handleStatusList 处理状态列表(如: INIT, RETRY)
     * @param limit            最大查询数量
     * @return 任务列表，按 uid, billNo, shEventId 升序排列
     */
    @Query(value = "SELECT t.id, t.bill_no, t.handle_status,  t.sharding_key, t.adjust_id, " +
            "t.sh_event_id, t.uid, t.loan_log, t.term_log, t.term_ext_log, t.fail_reason, " +
            "t.created_at, t.created_by, t.updated_at, t.updated_by, t.jpa_version " +
            "FROM loan_log_sync_task t " +
            "WHERE t.sharding_key = ?1 " +
            "AND t.handle_status IN (?2) " +
            "ORDER BY t.uid, t.bill_no, t.sh_event_id ASC " +
            "LIMIT ?3",
            nativeQuery = true)
    List<LoanLogSyncTaskEntity> findByShardKeyAndStatusWithLimit(
            int shardingKey,
            List<String> handleStatusList,
            int limit
    );

    /**
     * 分片查询待处理任务(支持多状态查询和数量限制)
     *
     * @param uid      用户ID
     * @param billNo   借据编号
     * @param handleStatusList 处理状态列表(如: INIT, RETRY)
     * @return 待处理任务列表
     */
    @Query("select t from LoanLogSyncTaskEntity t where t.uid =?1 and t.billNo =?2 AND t.handleStatus IN (?3)")
    List<LoanLogSyncTaskEntity> findAllByUidAndBillNo(String uid, String billNo, List<String> handleStatusList);

    /**
     * 根据 adjustId 和 billNo 查询任务（幂等性检查）
     *
     * @param adjustId 变更流水号
     * @param billNo   借据编号
     * @return 任务列表
     */
    @Query("select t from LoanLogSyncTaskEntity t where t.adjustId = ?1 and t.billNo = ?2")
    List<LoanLogSyncTaskEntity> findByAdjustIdAndBillNo(String adjustId, String billNo);
}
