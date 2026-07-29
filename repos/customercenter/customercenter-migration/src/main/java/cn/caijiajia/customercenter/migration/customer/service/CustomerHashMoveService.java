package cn.caijiajia.customercenter.migration.customer.service;

import cn.caijiajia.customercenter.customer.po.CustomerHash;
import cn.caijiajia.customercenter.customer.repository.CustomerHashRepo;
import cn.caijiajia.customercenter.migration.customer.po.MigrationHash;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.PersonasDataMapper;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 客户增量hash数据迁移
 *
 * @author 黄士民
 * @date 2024/7/4 15:52
 */
@Slf4j
@Service
public class CustomerHashMoveService implements IDataSynHandle<MigrationHash> {

    @Autowired
    private PersonasDataMapper personasDataMapper;

    @Autowired
    private CustomerHashRepo customerHashRepo;

    /**
     * 这是历史同步，不用
     *
     * @param minId 最小id
     * @param maxId 最大id
     * @return
     */
    @Override
    public List<MigrationHash> fetchData(Long minId, Long maxId) {
        return null;
    }

    /**
     * 使用增量同步的方法
     *
     * @param task
     * @return
     */
    @Override
    public List<MigrationHash> fetchDataByPk(IncrementDataSynTask task) {
        MigrationHash customerHash = personasDataMapper.queryPersonasUserHashByUid(task.getDataPk());
        return customerHash == null ? null : Lists.newArrayList(customerHash);
    }

    /**
     * 执行历史数据同步的方法
     *
     * @param personasHash 数据
     * @return
     * @throws SkipSynException
     */
    @Override
    public boolean synData(MigrationHash personasHash) throws SkipSynException {
        return true;
    }

    /**
     * 同步用户hash数据，
     * 这里注意，personas是先insert，再update用户的certificate_no_sha256字段
     * 所以personas里，一个用户再1分钟左右会有两条变更记录，一条查询，一条更新256字段
     *
     * @param personasHash  需要同步的数据
     * @param operationType 数据操作类型
     *                      如果返回 false，记录异常信息为：同步失败，任务会下次重新执行，且重试次数不会增加（可能会重复一直执行），适合需要等待某个更新时使用；
     *                      如果返回 true，记录异常信息为：同步成功，任务结束；
     * @return
     */
    @Override
    public boolean synIncrementData(MigrationHash personasHash, String operationType) {
        // 优先查询新客户中心有没有数据
        CustomerHash localHash = customerHashRepo.findHashByUid(personasHash.getUid());
        CustomerHash updateHash = new CustomerHash();
        try {
            if (localHash == null) {
                log.info("{}HASH数据为空，保存数据", personasHash.getUid());
                BeanUtils.copyProperties(personasHash, updateHash);
                // 执行插入
                customerHashRepo.save(updateHash);
            } else {
                // 如果personas的更新时间在客户中心的更新时间后，使用personas的数据覆盖
                // 通过复写对象的equals方法，比较两个对象的值是否相等，并且personas的更新时间大于客户中心的，就更新
                BeanUtils.copyProperties(personasHash, updateHash);
                if (!localHash.equals(updateHash) && localHash.getUpdatedAt().before(updateHash.getUpdatedAt())) {
                    log.info("{}HASH数据变更，更新数据", personasHash.getUid());
                    updateHash.setId(localHash.getId());
                    customerHashRepo.updateByPrimaryKey(updateHash);
                } else {
                    log.info("{}HASH数据一致，无需更新数据", personasHash.getUid());
                }
            }
        } catch (BeansException e) {
            log.warn("客户hash数据增量数据同步异常，uid:{}", personasHash.getUid());
            throw new RuntimeException(e);
        }
        return true;
    }

}
