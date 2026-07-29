package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.base.enums.CustomerAddressType;
import cn.caijiajia.customercenter.customer.mapper.CustomerAddressInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerAddressInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * 地址表的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerAddressInfoRepo extends BaseRepository<CustomerAddressInfo, CustomerAddressInfoMapper> {

    /**
     * 根据uid + 地址类型获取地址信息
     *
     * @param uid         客户uid
     * @param addressType 地址类型 {@link CustomerAddressType}
     * @return
     */
    public CustomerAddressInfo findCustomerAddressInfoByAddressType(String uid, String addressType) {
        Condition<CustomerAddressInfo> condition = new Condition<>(CustomerAddressInfo.class);
        condition.and()
                .andEqual(CustomerAddressInfo::getUid, uid)
                .andEqual(CustomerAddressInfo::getAddressType, addressType);

        return findOne(condition);
    }

    /**
     * 根据id列表查询地址信息
     *
     * @param idList id列表
     * @return 地址信息列表
     */
    public List<CustomerAddressInfo> findByIds(List<Long> idList) {
        if (CollectionUtils.isEmpty(idList)) {
            return new ArrayList<>(0);
        }
        Condition<CustomerAddressInfo> condition = new Condition(CustomerAddressInfo.class);
        condition.and().andIn(CustomerAddressInfo::getId, idList);
        return findAllByCondition(condition);
    }

    /**
     * 根据uid + 地址类型查询地址，并根据id倒序排序，返回第一条
     *
     * @param customerNo         客户号
     * @param addressType 地址类型 {@link CustomerAddressType}
     * @return 地址信息列表
     */
    public CustomerAddressInfo findByCustomerNoAndAddressTypeLast(String customerNo, String addressType) {
        Condition<CustomerAddressInfo> condition = new Condition(CustomerAddressInfo.class);
        condition.and().andEqual(CustomerAddressInfo::getCustomerNo, customerNo);
        condition.and().andEqual(CustomerAddressInfo::getAddressType, addressType);
        Hints<CustomerAddressInfo> hints = new Hints<CustomerAddressInfo>().addSort(CustomerAddressInfo::getId, Direction.DESC);
        hints.limit(1);
        List<CustomerAddressInfo> infos = findAllByConditionHints(condition, hints);
        if (CollectionUtils.isNotEmpty(infos)) {
            return infos.get(0);
        }
        return null;
    }

    /**
     * 查询用户所有地址，并根据id倒序排序
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 地址列表
     */
    public List<CustomerAddressInfo> findAll(String uid, String channel) {
        Condition<CustomerAddressInfo> condition = new Condition(CustomerAddressInfo.class);
        condition.and().andEqual(CustomerAddressInfo::getUid, uid);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(CustomerAddressInfo::getChannel, channel);
        }
        Hints<CustomerAddressInfo> hints = new Hints<CustomerAddressInfo>().addSort("id", Direction.DESC);
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 根据地址类型查询地址，并根据id倒序排序
     *
     * @param uid         用户id
     * @param channel     渠道
     * @param addressType 地址类型
     * @return 地址信息列表
     */
    public List<CustomerAddressInfo> findByAddressType(String uid, String channel, String addressType) {
        Condition<CustomerAddressInfo> condition = new Condition(CustomerAddressInfo.class);
        condition.and().andEqual(CustomerAddressInfo::getUid, uid);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(CustomerAddressInfo::getChannel, channel);
        }
        if (StringUtils.isNotBlank(addressType)) {
            condition.and().andEqual(CustomerAddressInfo::getAddressType, addressType);
        }
        Hints<CustomerAddressInfo> hints = new Hints<CustomerAddressInfo>().addSort(CustomerAddressInfo::getId, Direction.DESC);
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 根据地址类型查询地址，并根据创建时间倒序排序
     *
     * @param uid         用户id
     * @param channel     渠道
     * @param addressType 地址类型
     * @return 地址信息列表
     */
    public List<CustomerAddressInfo> findAddressSortByCreatedAt(String uid, String channel, String addressType) {
        Condition<CustomerAddressInfo> condition = new Condition(CustomerAddressInfo.class);
        condition.and().andEqual(CustomerAddressInfo::getUid, uid);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(CustomerAddressInfo::getChannel, channel);
        }
        if (StringUtils.isNotBlank(addressType)) {
            condition.and().andEqual(CustomerAddressInfo::getAddressType, addressType);
        }
        Hints<CustomerAddressInfo> hints = new Hints<CustomerAddressInfo>().addSort(CustomerAddressInfo::getCreatedAt, Direction.DESC);
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 删除所有地址
     *
     * @param uid 用户id
     */
    public void deleteAll(String uid) {
        Condition<CustomerAddressInfo> condition = new Condition(CustomerAddressInfo.class);
        condition.and().andEqual(CustomerAddressInfo::getUid, uid);
        delete(condition);
    }
}
