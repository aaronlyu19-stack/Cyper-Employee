package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.base.enums.CustomerParseAddressTypeEnum;
import cn.caijiajia.customercenter.customer.mapper.CustomerAddressParseInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerAddressParseInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

/**
 * 用户地址解析信息表的数据操作类
 *
 * @author 黄士民
 * @date 2024/5/13 17:32
 */
@Repository
public class CustomerAddressParseInfoRepo extends BaseRepository<CustomerAddressParseInfo, CustomerAddressParseInfoMapper> {

    /**
     * 根据uid + 地址类型，查询所有的数据
     *
     * @param uid         客户uid
     * @param addressType 地址类型 {@link CustomerParseAddressTypeEnum}
     * @return 返回查询到的所有数据
     */
    public List<CustomerAddressParseInfo> listUserAddressInfo(String uid, Set<Integer> addressType) {
        Condition<CustomerAddressParseInfo> condition = new Condition<>(CustomerAddressParseInfo.class);
        condition.and()
                .andEqual(CustomerAddressParseInfo::getUid, uid)
                .andEqual(CustomerAddressParseInfo::getIsDeleted, false)
                .andIn(CustomerAddressParseInfo::getParseType, addressType);

        return findAllByCondition(condition);
    }

    /**
     * 根据uid + 地址类型，查询一条数据
     *
     * @param uid         客户uid
     * @param addressType 地址类型
     * @return 返回查询到的地址数据
     */
    public CustomerAddressParseInfo queryUserAddressInfo(String uid, Integer addressType) {
        Condition<CustomerAddressParseInfo> condition = new Condition<>(CustomerAddressParseInfo.class);
        condition.and()
                .andEqual(CustomerAddressParseInfo::getUid, uid)
                .andEqual(CustomerAddressParseInfo::getIsDeleted, false)
                .andEqual(CustomerAddressParseInfo::getParseType, addressType);


        return findOne(condition);
    }

    /**
     * 逻辑删除
     *
     * @param uid
     * @param code
     */
    public void deleteAddressParseInfo(String uid, Integer code) {
        CustomerAddressParseInfo updateParseInfo = new CustomerAddressParseInfo();
        updateParseInfo.setIsDeleted(true);
        Condition<CustomerAddressParseInfo> condition = new Condition<>(CustomerAddressParseInfo.class);
        condition.and()
                .andEqual(CustomerAddressParseInfo::getUid, uid)
                .andEqual(CustomerAddressParseInfo::getParseType, code);
        update(updateParseInfo, condition);
    }
}
