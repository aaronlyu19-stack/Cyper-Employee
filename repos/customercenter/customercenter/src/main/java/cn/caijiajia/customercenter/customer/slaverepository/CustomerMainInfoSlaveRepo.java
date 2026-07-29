package cn.caijiajia.customercenter.customer.slaverepository;

import cn.caijiajia.customercenter.customer.po.CustomerMainInfo;
import cn.caijiajia.customercenter.customer.slavemapper.CustomerMainInfoSlaveMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;


/**
 * 核心数据表操作类-从库
 *
 * @author 付晓飞
 * @date 2025/3/31 16:12
 */
@Repository
public class CustomerMainInfoSlaveRepo {

    @Resource
    private CustomerMainInfoSlaveMapper customerMainInfoSlaveMapper;

    /**
     * 根据主键id范围查询核心数据表
     * 查询数据范围：[minId, maxId]
     *
     * @param minId     最小id
     * @param maxId     最大id
     * @return  数据列表
     */
    public List<CustomerMainInfo> findByIdRange(long minId, long maxId) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andLessThanEqual(CustomerMainInfo::getId, maxId)
                .andGreaterThanEqual(CustomerMainInfo::getId, minId);
        return customerMainInfoSlaveMapper.findAllByCondition(condition);
    }

    /**
     * 根据主键id查询核心数据表
     *
     * @param id    主键id
     * @return  数据列表
     */
    public CustomerMainInfo findById(Long id) {
        return customerMainInfoSlaveMapper.findByPrimaryKey(id);
    }

    /**
     * 根据主键id查询核心数据表
     *
     * @param uid    客户id
     * @return  数据列表
     */
    public CustomerMainInfo findByUid(String uid) {
        Condition<CustomerMainInfo> condition = new Condition<>(CustomerMainInfo.class);
        condition.and().andEqual(CustomerMainInfo::getUid, uid);
        return customerMainInfoSlaveMapper.findOne(condition);
    }

}
