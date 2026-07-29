package cn.caijiajia.customercenter.migration.customer.service;

import cn.caijiajia.customercenter.customer.po.CustomerAddressParseInfo;
import cn.caijiajia.customercenter.customer.repository.CustomerAddressParseInfoRepo;
import cn.caijiajia.customercenter.migration.customer.po.MigrationAddressParseInfo;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.PersonasDataMapper;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 客户中心地址解析服务增量同步
 *
 * @author 黄士民
 * @date 2024/7/4 15:52
 */
@Slf4j
@Service
public class CustomerParseAddressInfoMoveService implements IDataSynHandle<MigrationAddressParseInfo> {

    @Autowired
    private PersonasDataMapper personasDataMapper;

    @Autowired
    private CustomerAddressParseInfoRepo customerAddressParseInfoRepo;

    /**
     * 历史同步方法，无用
     *
     * @param minId 最小id
     * @param maxId 最大id
     * @return
     */
    @Override
    public List<MigrationAddressParseInfo> fetchData(Long minId, Long maxId) {
        return null;
    }

    /**
     * 增量同步方法，使用这个
     *
     * @param task 任务参数
     * @return
     */
    @Override
    public List<MigrationAddressParseInfo> fetchDataByPk(IncrementDataSynTask task) {

        MigrationAddressParseInfo migrationAddressParseInfo = personasDataMapper.queryPersonasUserAddressParseInfo(task.getDataTable(), Long.valueOf(task.getDataPk()));

        return migrationAddressParseInfo == null ? null : Lists.newArrayList(migrationAddressParseInfo);
    }

    /**
     * 执行历史数据的同步迁移
     *
     * @param migrationAddressParseInfo 数据
     * @return
     * @throws SkipSynException
     */
    @Override
    public boolean synData(MigrationAddressParseInfo migrationAddressParseInfo) throws SkipSynException {
        return true;
    }

    /**
     * 开始执行增量数据的同步迁移
     *
     * @param migrationAddressParseInfo 需要同步的数据
     * @param operationType             数据操作类型
     *                                  如果返回 false，记录异常信息为：同步失败，任务会下次重新执行，且重试次数不会增加（可能会重复一直执行），适合需要等待某个更新时使用；
     *                                  如果返回 true，记录异常信息为：同步成功，任务结束；
     * @return
     */
    @Override
    public boolean synIncrementData(MigrationAddressParseInfo migrationAddressParseInfo, String operationType) {
        CustomerAddressParseInfo updateParseInfo = new CustomerAddressParseInfo();

        // 根据uid + type查询唯一有效的数据
        CustomerAddressParseInfo localAddressParseInfo = customerAddressParseInfoRepo.queryUserAddressInfo(migrationAddressParseInfo.getUid(), migrationAddressParseInfo.getParseType());
        try {
            if (localAddressParseInfo != null) {
                BeanUtils.copyProperties(migrationAddressParseInfo, updateParseInfo);
                // 当前数据和personas的不一致，增量数据以personas为准进行更新
                if (!localAddressParseInfo.equals(updateParseInfo)) {
                    log.info("{}地址解析数据不一致，更新数据", migrationAddressParseInfo.getUid() + "#" +migrationAddressParseInfo.getParseType());
                    CustomerAddressParseInfo deletedInfo = new CustomerAddressParseInfo();
                    // 将本地数据更新为失效
                    deletedInfo.setId(localAddressParseInfo.getId());
                    deletedInfo.setIsDeleted(true);
                    customerAddressParseInfoRepo.updateByPrimaryKey(deletedInfo);
                    // 保存一份新数据
                    customerAddressParseInfoRepo.save(updateParseInfo);
                } else {
                    log.info("{}地址解析数据一致，无需处理", migrationAddressParseInfo.getUid() + "#" +migrationAddressParseInfo.getParseType());
                }
            } else {
                log.info("{}地址解析数据不存在，保存数据", migrationAddressParseInfo.getUid() + "#" +migrationAddressParseInfo.getParseType());
                // 无数据存在，保存一份新数据
                BeanUtils.copyProperties(migrationAddressParseInfo, updateParseInfo);
                customerAddressParseInfoRepo.save(updateParseInfo);
            }
        } catch (BeansException e) {
            log.warn("客户地址解析执行增量数据同步失败:{}", JSONObject.toJSONString(migrationAddressParseInfo));
            throw new RuntimeException(e);
        }

        return true;
    }
}
