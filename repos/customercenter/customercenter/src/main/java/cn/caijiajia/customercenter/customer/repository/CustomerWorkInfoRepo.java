package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerWorkInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerWorkInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 客户工作信息的数据操作类
 *
 * @author 林选伟
 * @date 2024/4/23 12:03
 */
@Repository
public class CustomerWorkInfoRepo extends BaseRepository<CustomerWorkInfo, CustomerWorkInfoMapper> {

    /**
     * 查找工作信息列表
     *
     * @param uid     用户ID
     * @param channel 渠道
     * @return 工作信息列表
     */
    public List<CustomerWorkInfo> findAll(String uid, String channel) {
        if (StringUtils.isEmpty(uid)) {
            return null;
        }
        Condition<CustomerWorkInfo> condition = new Condition<>(CustomerWorkInfo.class);
        condition.and().andEqual(CustomerWorkInfo::getUid, uid);
        if (StringUtils.isNotEmpty(channel)) {
            condition.and().andEqual(CustomerWorkInfo::getChannel, channel);
        }
        return findAllByCondition(condition);
    }
}
