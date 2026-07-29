package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerHousingFundInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerHousingFundInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户公积金的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerHousingFundInfoRepo extends BaseRepository<CustomerHousingFundInfo, CustomerHousingFundInfoMapper> {

    /**
     * 根据uid + customerNo（如有）查询公积金信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 公积金信息
     */
    public List<CustomerHousingFundInfo> queryHousingFundInfoByUidCustomerNoChannel(String uid, String customerNo, String channel) {
        Condition<CustomerHousingFundInfo> condition = new Condition<>(CustomerHousingFundInfo.class);
        QueryCondition<CustomerHousingFundInfo> queryCondition = condition.and()
                .andEqual(CustomerHousingFundInfo::getUid, uid);

        Optional.ofNullable(customerNo).ifPresent(n -> queryCondition.andEqual(CustomerHousingFundInfo::getCustomerNo, n));
        Optional.ofNullable(channel).ifPresent(c -> queryCondition.andEqual(CustomerHousingFundInfo::getChannel, c));

        return findAllByCondition(condition);
    }

    /**
     * 根据uid + customerNo（如有）查询公积金信息
     *
     * @param uid               客户uid
     * @param channel           渠道
     * @param authorizationCode 授权码
     * @return 公积金信息
     */
    public CustomerHousingFundInfo queryHousingFundInfoByUidCode(String uid, String channel, String authorizationCode) {
        Condition<CustomerHousingFundInfo> condition = new Condition<>(CustomerHousingFundInfo.class);
        condition.and()
                .andEqual(CustomerHousingFundInfo::getUid, uid)
                .andEqual(CustomerHousingFundInfo::getAuthorizationCode, authorizationCode);

        Optional.ofNullable(channel).ifPresent(c -> condition.and().andEqual(CustomerHousingFundInfo::getChannel, c));

        return findOne(condition);
    }
}
