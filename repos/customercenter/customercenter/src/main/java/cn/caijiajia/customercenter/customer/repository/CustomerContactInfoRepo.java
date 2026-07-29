package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerContactInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerContactInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 联系人表的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerContactInfoRepo extends BaseRepository<CustomerContactInfo, CustomerContactInfoMapper> {

    /**
     * 查找有效客户联系人列表
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 客户渠道信息
     */
    public List<CustomerContactInfo> findAllValid(String uid, String channel) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and().andEqual(CustomerContactInfo::getUid, uid);
        condition.and().andEqual(CustomerContactInfo::getIsValid, true);
        if (StringUtils.isNotEmpty(channel)) {
            condition.and().andEqual(CustomerContactInfo::getChannel, channel);
        }
        return findAllByCondition(condition);
    }

    /**
     * 查找客户联系人列表(所有)
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 客户渠道信息
     */
    public List<CustomerContactInfo> findAll(String uid, String channel) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and().andEqual(CustomerContactInfo::getUid, uid);
        if (StringUtils.isNotEmpty(channel)) {
            condition.and().andEqual(CustomerContactInfo::getChannel, channel);
        }
        return findAllByCondition(condition);
    }

    /**
     * 删除指定手机号的联系人
     *
     * @param uid     用户ID
     * @param channel 渠道
     */
    public int deleteAll(String uid, String channel) {
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and().andEqual(CustomerContactInfo::getUid, uid);
        if (StringUtils.isNotEmpty(channel)) {
            condition.and().andEqual(CustomerContactInfo::getChannel, channel);
        }
        return delete(condition);
    }

    /**
     * 删除指定手机号的联系人
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @param mobile  联系人手机号
     * @return 删除结果条数
     */
    public int deleteAll(String uid, String channel, String mobile) {
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        condition.and().andEqual(CustomerContactInfo::getUid, uid)
                .andEqual(CustomerContactInfo::getChannel, channel)
                .andEqual(CustomerContactInfo::getContactMobile, mobile);
        return delete(condition);
    }

    /**
     * 将指定的客户联系人列表置为失效
     *
     * @param customerContactInfos 联系人列表
     */
    public void invalidContactList(List<CustomerContactInfo> customerContactInfos) {
        for (CustomerContactInfo customerContactInfo : customerContactInfos) {
            CustomerContactInfo target = CustomerContactInfo.builder()
                    .id(customerContactInfo.getId())
                    .isValid(false).build();
            updateByPrimaryKeyHints(target, new Hints<CustomerContactInfo>().ignoreNullValue(true));
        }
    }

    /**
     * 使用户联系人失效
     *
     * @param uid            用户ID
     * @param channel        渠道
     * @param mobileOrderMap
     * @return 删除结果条数
     */
    public int invalidAll(String uid, String channel, Map<String, Byte> mobileOrderMap) {
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        QueryCondition<CustomerContactInfo> queryCondition = condition.and().andEqual(CustomerContactInfo::getUid, uid)
                .andEqual(CustomerContactInfo::getChannel, channel)
                .andEqual(CustomerContactInfo::getIsValid, true);
        if (mobileOrderMap != null && mobileOrderMap.size() > 0) {
            queryCondition.andIn(CustomerContactInfo::getContactOrder, mobileOrderMap.values());
            QueryCondition<CustomerContactInfo> or = condition.or();
            or.andIn(CustomerContactInfo::getContactMobile, mobileOrderMap.keySet())
                    .andEqual(CustomerContactInfo::getUid, uid)
                    .andEqual(CustomerContactInfo::getChannel, channel)
                    .andEqual(CustomerContactInfo::getIsValid, true);
        }
        CustomerContactInfo target = CustomerContactInfo.builder().isValid(false).build();
        return updateByHints(target, condition, new Hints<CustomerContactInfo>().ignoreNullValue(true));
    }

    /**
     * 使用户联系人失效
     *
     * @param uid      用户ID
     * @param channel  渠道
     * @param byteList
     * @return 删除结果条数
     */
    public int invalidAllMigration(String uid, String channel, Set<Byte> byteList) {
        Condition<CustomerContactInfo> condition = new Condition<>(CustomerContactInfo.class);
        QueryCondition<CustomerContactInfo> queryCondition = condition.and().andEqual(CustomerContactInfo::getUid, uid)
                .andEqual(CustomerContactInfo::getChannel, channel)
                .andEqual(CustomerContactInfo::getIsValid, true);
        if (byteList != null && !byteList.isEmpty()) {
            queryCondition.andIn(CustomerContactInfo::getContactOrder, byteList);
        }
        CustomerContactInfo target = CustomerContactInfo.builder().isValid(false).build();
        return updateByHints(target, condition, new Hints<CustomerContactInfo>().ignoreNullValue(true));
    }

}


