package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerSupplementInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerSupplementInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户补充信息持久层
 *
 * @author 付晓飞
 * @date 2024/6/27 下午8:14
 */
@Repository
public class CustomerSupplementInfoRepo extends BaseRepository<CustomerSupplementInfo, CustomerSupplementInfoMapper> {

    /**
     * 查询符合参数的所有补件信息
     *
     * @param uid      用户uid
     * @param type     补件类型
     * @param scene    一级场景
     * @param secScene 二级场景
     * @return 返回补件数据
     */
    public List<CustomerSupplementInfo> findSupplementInfoByUidTypeSceneSecScene(String uid, String type, String scene, String secScene) {
        Condition<CustomerSupplementInfo> condition = new Condition<>(CustomerSupplementInfo.class);
        QueryCondition<CustomerSupplementInfo> queryCondition = condition.and().andEqual(CustomerSupplementInfo::getUid, uid);

        Optional.ofNullable(type).ifPresent(t -> queryCondition.andEqual(CustomerSupplementInfo::getType, t));
        Optional.ofNullable(scene).ifPresent(t -> queryCondition.andEqual(CustomerSupplementInfo::getScene, t));
        Optional.ofNullable(secScene).ifPresent(t -> queryCondition.andEqual(CustomerSupplementInfo::getSecScene, t));

        // 根据更新时间倒叙查找
        Hints<CustomerSupplementInfo> hints = new Hints<CustomerSupplementInfo>().addSort("updated_at", Direction.DESC);

        return findAllByConditionHints(condition, hints);
    }

    /**
     * 根据流水号查询补建信息
     *
     * @param bizSerial
     * @return
     */
    public CustomerSupplementInfo findSupplementInfoByBizSerial(String bizSerial) {
        Condition<CustomerSupplementInfo> condition = new Condition<>(CustomerSupplementInfo.class);
        condition.and().andEqual(CustomerSupplementInfo::getBizSerial, bizSerial);
        return findOne(condition);
    }

    /**
     * 同步资产、公积金数据
     *
     * @param assetsList
     * @param minId
     * @param maxId
     * @return
     */
    public List<CustomerSupplementInfo> findAssetsAndHouingFundInfo(List<String> assetsList, Long minId, Long maxId) {

        Condition<CustomerSupplementInfo> condition = new Condition<>(CustomerSupplementInfo.class);
        condition.and()
                .andIn(CustomerSupplementInfo::getType, assetsList)
                .andBetween(CustomerSupplementInfo::getId, minId, maxId);

        return findAllByCondition(condition);
    }
}
