package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerNoMappingMapper;
import cn.caijiajia.customercenter.customer.po.CustomerNoMapping;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

/**
 * 客户号-uid映射关系表操作
 *
 * @author 黄昊
 * @date 2024/10/22 11:24 AM
 */
@Repository
public class CustomerNoMappingRepo extends BaseRepository<CustomerNoMapping, CustomerNoMappingMapper> {

    /**
     * 插入客户号-uid映射关系
     *
     * @param customerNoMapping 客户号-uid映射关系
     */
    public void insert(CustomerNoMapping customerNoMapping) {
        this.baseMapper.save(customerNoMapping);
    }

    /**
     * 根据uid获取 客户号-uid映射关系
     *
     * @param uid 用户id
     * @return 客户号-uid映射关系
     */
    public CustomerNoMapping getCustomerNoMappingByUid(String uid) {
        Condition<CustomerNoMapping> condition = new Condition<>(CustomerNoMapping.class);
        condition.and().andEqual(CustomerNoMapping::getUid, uid);
        return this.baseMapper.findOne(condition);
    }

    /**
     * 根据customerNo获取 客户号-uid映射关系
     *
     * @param customerNo 客户号
     * @return 客户号-uid映射关系
     */
    public CustomerNoMapping getCustomerNoMappingByCustomerNo(String customerNo) {
        Condition<CustomerNoMapping> condition = new Condition<>(CustomerNoMapping.class);
        condition.and().andEqual(CustomerNoMapping::getCustomerNo, customerNo);
        return this.baseMapper.findOne(condition);
    }

    /**
     * uid+customerNo查询映射关系数据
     *
     * @param uid        用户id
     * @param customerNo 客户号
     * @return uid-customerno映射关系
     */
    public CustomerNoMapping getCustomerNoMapping(String uid, String customerNo) {
        Condition<CustomerNoMapping> condition = new Condition<>(CustomerNoMapping.class);
        condition.and().andEqual(CustomerNoMapping::getCustomerNo, customerNo)
                .andEqual(CustomerNoMapping::getUid, uid);
        return this.baseMapper.findOne(condition);
    }
}
