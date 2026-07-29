package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerChannelInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerChannelInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 渠道表的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerChannelInfoRepo extends BaseRepository<CustomerChannelInfo, CustomerChannelInfoMapper> {
    /**
     * 查找客户
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 客户渠道信息
     */
    public CustomerChannelInfo findOne(String uid, String channel) {
        Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
        condition.and()
                .andEqual(CustomerChannelInfo::getUid, uid)
                .andEqual(CustomerChannelInfo::getChannel, channel);
        return findOne(condition);
    }
    /**
     * 根据UID查找客户渠道信息列表
     *
     * @param uid     用户ID
     * @return 客户渠道信息列表
     */
    public List<CustomerChannelInfo> findByUid(String uid) {
        Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
        condition.and()
                .andEqual(CustomerChannelInfo::getUid, uid);
        return findAllByCondition(condition);
    }

    /**
     * 更新客户支付宝账户信息
     *
     * @param uid 客户uid
     * @param account 支付宝账号
     */
    public void updateCustomerAlipayAccount(String uid, String account,String channel) {
        //更新支付宝账号
        Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
        condition.and().andEqual(CustomerChannelInfo::getUid, uid).andEqual(CustomerChannelInfo::getChannel, channel);
        CustomerChannelInfo customerChannel = CustomerChannelInfo.builder().alipayAccount(account).build();
        update(customerChannel,condition);
    }

    /**
     * 根据uid删除客户渠道信息
     *
     * @param uid 客户uid
     */
    public void deleteByUid(String uid) {
        Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
        condition.and().andEqual(CustomerChannelInfo::getUid, uid);
        delete(condition);
    }

    public CustomerChannelInfo findByCustomerNoLast(String customerNo) {
        Condition<CustomerChannelInfo> condition = new Condition<>(CustomerChannelInfo.class);
        condition.and().andEqual(CustomerChannelInfo::getCustomerNo, customerNo);
        Hints<CustomerChannelInfo> hints = new Hints<>();
        hints.addSort(CustomerChannelInfo::getUpdatedAt, Direction.DESC);
        hints.limit(1);
        List<CustomerChannelInfo> channelInfos = findAllByConditionHints(condition, hints);
        if (channelInfos.isEmpty()) {
            return new CustomerChannelInfo();
        }
        return channelInfos.get(0);
    }

    /**
     * 更新客户渠道收入上下限(不忽略空值)
     *
     * @param uid 用户ID
     * @param incomeLowerLimit 收入下限，单位元
     * @param incomeUpperLimit 收入上限，单位元
     */
    public void updateIncomeRange(String uid, Integer incomeLowerLimit, Integer incomeUpperLimit) {
        baseMapper.updateIncomeRange(uid, incomeLowerLimit, incomeUpperLimit);
    }
}
