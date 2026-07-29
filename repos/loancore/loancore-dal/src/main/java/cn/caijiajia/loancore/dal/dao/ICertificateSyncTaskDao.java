package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;

import java.util.List;

/**
 * 凭证同步任务存储层服务接口
 *
 * @author wangzhicheng
 * @date 2025-11-17
 */
public interface ICertificateSyncTaskDao extends IBaseDao {

    /**
     * 批量保存凭证同步任务
     *
     * @param syncTaskList 凭证同步任务列表
     */
    void batchSave(List<CertificateSyncTaskDO> syncTaskList);

    /**
     * 查询凭证同步任务
     *
     * @param shardingItem 分片索引
     * @param shardingTotal 分片总数
     * @param limit 查询数量
     * @return 凭证同步任务列表
     */
    List<CertificateSyncTaskDO> findCertificateSyncTasks(Integer shardingItem, Integer shardingTotal, Integer limit);

    /**
     * 查询所有凭证同步任务
     *
     * @return 凭证同步任务列表
     */
    List<CertificateSyncTaskDO> findAll();

    /**
     * 批量删除凭证同步任务
     *
     * @param ids 凭证同步任务ID列表
     */
    void batchDelete(List<Long> ids);

}
