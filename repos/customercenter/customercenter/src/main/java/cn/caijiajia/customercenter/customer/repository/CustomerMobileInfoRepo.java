package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerMobileInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerMobileInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 客户号码信息的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerMobileInfoRepo extends BaseRepository<CustomerMobileInfo, CustomerMobileInfoMapper> {

    /**
     * 获取客户所有联系方式
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 各个渠道的联系方式
     */
    public List<CustomerMobileInfo> findAllByUid(String uid, String channel) {
        Condition<CustomerMobileInfo> condition = new Condition<>(CustomerMobileInfo.class);
        condition.and().andEqual(CustomerMobileInfo::getUid, uid);
        if (StringUtils.isNotEmpty(channel)) {
            condition.and().andEqual(CustomerMobileInfo::getChannel, channel);
        }
        return findAllByCondition(condition);
    }

    /**
     * 获取某个客户最新联系方式
     *
     * @param customerNo 客户编号
     * @param mobileType 手机类型
     * @return 联系方式
     */
    public List<CustomerMobileInfo> findLastMobile(String customerNo, String mobileType) {
        Condition<CustomerMobileInfo> condition = new Condition<>(CustomerMobileInfo.class);
        condition.and().andEqual(CustomerMobileInfo::getCustomerNo, customerNo)
                .andEqual(CustomerMobileInfo::getMobileType, mobileType);
        Hints<CustomerMobileInfo> hints = new Hints<>();
        hints.addSort(CustomerMobileInfo::getId, Direction.DESC);
        hints.limit(1);
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 获取某个联系方式
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @param mobile  手机号
     * @return 联系方式
     */
    public CustomerMobileInfo findOne(String uid, String channel, String mobile) {
        Condition<CustomerMobileInfo> condition = new Condition<>(CustomerMobileInfo.class);
        condition.and().andEqual(CustomerMobileInfo::getUid, uid)
                .andEqual(CustomerMobileInfo::getMobile, mobile)
                .andEqual(CustomerMobileInfo::getChannel, channel);
        return findOne(condition);
    }

    /**
     * 删除某个用户的所有联系方式
     * @param uid 用户ID
     */
    public void deleteAll(String uid) {
        Condition<CustomerMobileInfo> condition = new Condition<>(CustomerMobileInfo.class);
        condition.and().andEqual(CustomerMobileInfo::getUid, uid);
        delete(condition);
    }
}
