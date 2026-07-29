package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.dal.dao.ICertificateRecordDao;
import cn.caijiajia.loancore.dal.dao.ICertificateSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.CertificateRecordDO;
import cn.caijiajia.loancore.dal.dao.domain.CertificateSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CertificateConvert;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.CertificateSyncTaskConvert;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 凭证存储层代理
 * <p>
 * 该类作为凭证相关数据访问的代理层，封装了凭证同步任务和凭证记录的数据库操作。
 * 通过 DaoFactory 动态获取 DAO 实现，支持多租户架构下的数据源切换。
 * </p>
 *
 * @author wangzhicheng
 * @date 2025-11-17
 **/
@Repository
public class CertificateRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 批量保存凭证同步任务
     * <p>
     * 用于批量创建凭证同步任务记录，通常在发起大批量凭证同步时调用。
     * 该方法支持事务，如果批量保存过程中发生异常，会回滚所有任务记录。
     * </p>
     *
     * @param syncTaskList 凭证同步任务列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void batchSaveCertificateSyncTasks(List<CertificateSyncTaskDO> syncTaskList){
        daoFactory.getDao(ICertificateSyncTaskDao.class).batchSave(syncTaskList);
    }

    /**
     * 保存凭证记录
     * <p>
     * 根据同步任务的状态决定是否保存凭证记录：
     * - 如果任务状态为 SUCCESS，则将同步任务转换为凭证记录并保存
     * - 无论任务状态如何，都会更新同步任务的状态
     * </p>
     *
     * @param syncTaskDOList 凭证同步任务对象，包含同步状态和凭证信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveCertificateRecord(List<CertificateSyncTaskDO> syncTaskDOList){
        if (CollectionUtils.isEmpty(syncTaskDOList)) {
            return;
        }

        // 先更新同步任务状态
        daoFactory.getDao(ICertificateSyncTaskDao.class).batchSave(syncTaskDOList);

        // 再保存成功的凭证记录
        List<CertificateRecordDO> certificates = syncTaskDOList
                .stream()
                .filter(task -> TaskStatus.SUCCESS.name().equals(task.getTaskStatus()))
                .map(CertificateConvert.INSTANCE::convertDO)
                .collect(Collectors.toList());
        daoFactory.getDao(ICertificateRecordDao.class).batchSave(certificates);

    }

    /**
     * 查询凭证记录
     *
     * @param uid 用户ID
     * @param billNos 单据编号
     * @param certificateType 凭证类型
     * @return 凭证记录
     */
    public List<CertificateRecordDO> findCertificateRecords(String uid,
                                                            List<String> billNos,
                                                            String certificateType){
        return daoFactory.getDao(ICertificateRecordDao.class)
                .findCertificates(
                        uid,
                        billNos,
                        certificateType
                );
    }

    /**
     * 查询凭证记录
     *
     * @param uids 用户ID
     * @param billNos 单据编号
     * @return 凭证记录
     */
    public List<CertificateRecordDO> findCertificateRecords(List<String> uids,
                                                            List<String> billNos){
        return daoFactory.getDao(ICertificateRecordDao.class)
                .findCertificates(
                        uids,
                        billNos
                );
    }

    /**
     * 查询凭证同步任务
     *
     * @param shardingItem 分片索引
     * @param shardingTotal 分片总数
     * @param limit 查询数量限制
     * @return 凭证同步任务列表
     */
    public List<CertificateSyncTaskDO> findCertificateSyncTasks(Integer shardingItem, Integer shardingTotal, Integer limit){
        return daoFactory.getDao(ICertificateSyncTaskDao.class)
                .findCertificateSyncTasks(
                        shardingItem,
                        shardingTotal,
                        limit
                );
    }
}
