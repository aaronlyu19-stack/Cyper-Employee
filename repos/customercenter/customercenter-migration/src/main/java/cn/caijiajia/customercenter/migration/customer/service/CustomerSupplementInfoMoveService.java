package cn.caijiajia.customercenter.migration.customer.service;

import cn.caijiajia.customercenter.customer.po.CustomerSupplementInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerSupplementInfoRepo;
import cn.caijiajia.customercenter.migration.customer.po.MigrationSupplementInfo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.PersonasDataMapper;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 补件信息表增量同步
 *
 * @author 黄士民
 * @date 2024/7/4 15:52
 */
@Slf4j
@Service
public class CustomerSupplementInfoMoveService implements IDataSynHandle<MigrationSupplementInfo> {

    @Autowired
    private PersonasDataMapper personasDataMapper;

    @Autowired
    private CustomerSupplementInfoRepo customerSupplementInfoRepo;

    /**
     * 这便是存量历史数据同步，暂时不用
     *
     * @param minId 最小id
     * @param maxId 最大id
     * @return
     */
    @Override
    public List<MigrationSupplementInfo> fetchData(Long minId, Long maxId) {
        return personasDataMapper.queryPersonasSupplementInfoList(minId, maxId);
    }

    /**
     * 这边是增量数据保存，使用的这个
     *
     * @param task
     * @return
     */
    @Override
    public List<MigrationSupplementInfo> fetchDataByPk(IncrementDataSynTask task) {
        // 如果流水号为空，就不需要取查询数据
        if (StringUtils.isBlank(task.getDataPk())) {
            log.info("补件信息bizSerial为空，跳过处理，任务id为:{}", task.getId());
            return null;
        }
        List<MigrationSupplementInfo> migrationSupplementInfos = personasDataMapper.queryPersonasSupplementInfo(task.getDataPk());
        return migrationSupplementInfos == null ? null : migrationSupplementInfos;
    }

    /**
     * 执行历史数据同步任务
     *
     * @param migrationSupplementInfo 数据
     * @return
     * @throws SkipSynException
     */
    @Override
    public boolean synData(MigrationSupplementInfo migrationSupplementInfo) throws SkipSynException {
        return true;
    }

    /**
     * 用于增量消息同步
     *
     * @param migrationSupplementInfo 需要同步的数据
     * @param operationType           数据操作类型
     *                                如果返回 false，记录异常信息为：同步失败，任务会下次重新执行，且重试次数不会增加（可能会重复一直执行），适合需要等待某个更新时使用；
     *                                如果返回 true，记录异常信息为：同步成功，任务结束；
     * @return
     */
    @Override
    public boolean synIncrementData(MigrationSupplementInfo migrationSupplementInfo, String operationType) {
        CustomerSupplementInfo localSupplementInfo = customerSupplementInfoRepo.findSupplementInfoByBizSerial(migrationSupplementInfo.getBizSerial());
        try {
            // 补件目前只有新增逻辑，如果不存在直接保存即可
            if (localSupplementInfo == null) {
                CustomerSupplementInfo customerSupplementInfo = new CustomerSupplementInfo();
                BeanUtils.copyProperties(migrationSupplementInfo, customerSupplementInfo);
                customerSupplementInfoRepo.save(customerSupplementInfo);
            }
        } catch (BeansException e) {
            log.warn("客户补件信息同步失败，bizSerial为:{}", migrationSupplementInfo.getBizSerial());
            throw new RuntimeException(e);
        }

        return true;
    }
}
