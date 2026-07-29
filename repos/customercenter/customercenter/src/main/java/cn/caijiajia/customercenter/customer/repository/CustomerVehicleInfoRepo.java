package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerVehicleInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerVehicleInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.QueryCondition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 客户车辆的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerVehicleInfoRepo extends BaseRepository<CustomerVehicleInfo, CustomerVehicleInfoMapper> {

    /**
     * 根据uid + customerNo（如有）查询保险信息
     *
     * @param uid        客户uid
     * @param customerNo 客户ID
     * @return 保险信息
     */
    public List<CustomerVehicleInfo> queryVehicleInfoByUidCustomerNoChannel(String uid, String customerNo, String channel) {
        Condition<CustomerVehicleInfo> condition = new Condition<>(CustomerVehicleInfo.class);
        QueryCondition<CustomerVehicleInfo> queryCondition = condition.and()
                .andEqual(CustomerVehicleInfo::getUid, uid);

        Optional.ofNullable(customerNo).ifPresent(n -> queryCondition.andEqual(CustomerVehicleInfo::getCustomerNo, n));
        Optional.ofNullable(channel).ifPresent(n -> queryCondition.andEqual(CustomerVehicleInfo::getChannel, n));

        return findAllByCondition(condition);
    }

    /**
     * 根据uid + 渠道 + 车牌号查询车辆信息
     *
     * @param uid
     * @param channel
     * @param vehicleNo
     * @return
     */
    public CustomerVehicleInfo queryVehicleInfoByUidChannelVehicleNo(String uid, String channel, String vehicleNo) {
        Condition<CustomerVehicleInfo> condition = new Condition<>(CustomerVehicleInfo.class);
        QueryCondition<CustomerVehicleInfo> queryCondition = condition.and()
                .andEqual(CustomerVehicleInfo::getUid, uid);

        Optional.ofNullable(vehicleNo).ifPresent(n -> queryCondition.andEqual(CustomerVehicleInfo::getVehicleNo, n));
        Optional.ofNullable(channel).ifPresent(n -> queryCondition.andEqual(CustomerVehicleInfo::getChannel, n));

        return findOne(condition);
    }

}
