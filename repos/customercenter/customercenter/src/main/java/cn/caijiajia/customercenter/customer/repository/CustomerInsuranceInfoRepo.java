package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerInsuranceInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerInsuranceInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户保险的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerInsuranceInfoRepo extends BaseRepository<CustomerInsuranceInfo, CustomerInsuranceInfoMapper> {

    /**
     * 根据uid + customerNo（如有）查询保险信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 保险信息
     */
    public List<CustomerInsuranceInfo> queryInsuranceInfoByUidCustomerNoChannel(String uid, String customerNo, String channel) {
        Condition<CustomerInsuranceInfo> condition = new Condition<>(CustomerInsuranceInfo.class);
        QueryCondition<CustomerInsuranceInfo> queryCondition = condition.and()
                .andEqual(CustomerInsuranceInfo::getUid, uid);

        Optional.ofNullable(customerNo).ifPresent(n -> queryCondition.andEqual(CustomerInsuranceInfo::getCustomerNo, n));
        Optional.ofNullable(channel).ifPresent(n -> queryCondition.andEqual(CustomerInsuranceInfo::getChannel, n));

        return findAllByCondition(condition);
    }
}
