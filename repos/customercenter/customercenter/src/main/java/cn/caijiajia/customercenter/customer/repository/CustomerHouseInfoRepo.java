package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerHouseInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerHouseInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户房产的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerHouseInfoRepo extends BaseRepository<CustomerHouseInfo, CustomerHouseInfoMapper> {

    /**
     * 根据uid + customerNo（如有）查询房产信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 房产信息
     */
    public List<CustomerHouseInfo> queryHouseInfoByUidCustomerNoChannel(String uid, String customerNo, String channel) {
        Condition<CustomerHouseInfo> condition = new Condition<>(CustomerHouseInfo.class);
        QueryCondition<CustomerHouseInfo> queryCondition = condition.and()
                .andEqual(CustomerHouseInfo::getUid, uid);

        Optional.ofNullable(customerNo).ifPresent(n -> queryCondition.andEqual(CustomerHouseInfo::getCustomerNo, n));

        Optional.ofNullable(channel).ifPresent(c -> queryCondition.andEqual(CustomerHouseInfo::getChannel, c));

        return findAllByCondition(condition);
    }

    /**
     * 根据uid + 房产属性查询房产信息
     *
     * @param uid 用户uid
     * @param houseProperty 房产属性
     * @return
     */
    public List<CustomerHouseInfo> findHouseInfoByUidAndProperty(String uid, String houseProperty) {
        Condition<CustomerHouseInfo> condition = new Condition<>(CustomerHouseInfo.class);
        condition.and()
                .andEqual(CustomerHouseInfo::getUid, uid);

        if (StringUtils.isNotBlank(houseProperty)) {
            condition.and()
                    .andEqual(CustomerHouseInfo::getHouseProperty, houseProperty);
        }
        return findAllByCondition(condition);
    }
}
