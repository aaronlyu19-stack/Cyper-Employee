package cn.caijiajia.customercenter.migration.customer.service;

import cn.caijiajia.customercenter.base.enums.ContactSourceSceneEnum;
import cn.caijiajia.customercenter.customer.enums.PhoneTypeLatestEnum;
import cn.caijiajia.customercenter.customer.po.CustomerContactCollection;
import cn.caijiajia.customercenter.customer.repository.CustomerContactCollectionRepo;
import cn.caijiajia.customercenter.migration.customer.po.MigrationContactCollection;
import cn.caijiajia.customercenter.migration.job.datasyn.IDataSynHandle;
import cn.caijiajia.customercenter.migration.personas.mapper.PersonasDataMapper;
import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 客户中心号码服务增量迁移
 *
 * @author 黄士民
 * @date 2024/7/4 15:52
 */
@Slf4j
@Service
public class CustomerContactCollectionMoveService implements IDataSynHandle<MigrationContactCollection> {

    @Autowired
    private PersonasDataMapper personasDataMapper;

    @Autowired
    private CustomerContactCollectionRepo customerContactCollectionRepo;

    @Override
    public List<MigrationContactCollection> fetchData(Long minId, Long maxId) {
        return null;
    }

    @Override
    public List<MigrationContactCollection> fetchDataByPk(IncrementDataSynTask task) {
        // 根据表名和id获取数据
        MigrationContactCollection customerContactCollection = personasDataMapper.queryPersonasContactCollection(task.getDataTable(), Long.valueOf(task.getDataPk()));
        if (customerContactCollection == null) {
            return null;
        }
        customerContactCollection.setPhoneTypeLatest(customerContactCollection.getPhoneTypeLatest().length() > 1 ? "0" : customerContactCollection.getPhoneTypeLatest());

        return Lists.newArrayList(customerContactCollection);
    }

    /**
     * 历史数据同步
     *
     * @param personasContactCollection 数据
     * @return
     * @throws SkipSynException
     */
    @Override
    public boolean synData(MigrationContactCollection personasContactCollection) throws SkipSynException {
        return true;
    }

    /**
     * 1.获取本地数据
     * 2.本地为空，直接save
     * 3.本地不为空，判断数据是否一致 && 判断更新时间
     * 数据不一致并且本地更新时间在之前，重新更新数据
     *
     * @param personasContactCollection 需要同步的数据
     * @param operationType             数据操作类型
     *                                  如果返回 false，记录异常信息为：同步失败，任务会下次重新执行，且重试次数不会增加（可能会重复一直执行），适合需要等待某个更新时使用；
     *                                  如果返回 true，记录异常信息为：同步成功，任务结束；
     * @return
     */
    @Override
    public boolean synIncrementData(MigrationContactCollection personasContactCollection, String operationType) {
        try {
            CustomerContactCollection localContactCollection = customerContactCollectionRepo.findContactByUidAndPhoneTypeAndPhoneTypeLatestAndChannel(personasContactCollection.getUid(), personasContactCollection.getPhoneType(), PhoneTypeLatestEnum.EFFECTIVE.getNum(), null);
            CustomerContactCollection updateCollection = new CustomerContactCollection();
            if (localContactCollection == null) {
                log.info("{}号码服务数据为空，保存数据", personasContactCollection.getUid() + "#" +personasContactCollection.getPhoneType());
                // 本地数据为空，可直接保存
                BeanUtils.copyProperties(personasContactCollection, updateCollection);
                customerContactCollectionRepo.save(updateCollection);
            } else {
                BeanUtils.copyProperties(personasContactCollection, updateCollection);
                String sourceScene = localContactCollection.getSourceScene();
                // 对来源场景进行转换，转换成客户中心的新的枚举
                localContactCollection.setSourceScene(ContactSourceSceneEnum.covertSourceScene(sourceScene).name());
                if (!localContactCollection.equals(updateCollection) && localContactCollection.getUpdatedAt().before(updateCollection.getUpdatedAt())) {
                    log.info("{}号码服务数据不一致，更新数据", personasContactCollection.getUid() + "#" +personasContactCollection.getPhoneType());
                    // 需要根据id + uid进行修改
                    customerContactCollectionRepo.updateByPrimaryKeyAndUid(updateCollection, localContactCollection.getId(), localContactCollection.getUid());
                } else {
                    log.info("{}号码服务数据一致，无需更新数据", personasContactCollection.getUid() + "#" +personasContactCollection.getPhoneType());
                }
            }
        } catch (Exception e) {
            log.warn("号码服务增量数据同步失败:{}", JSONObject.toJSONString(personasContactCollection));
            throw new RuntimeException(e);
        }
        return true;
    }
}
