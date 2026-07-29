package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.CustomerEducationInfoMapper;
import cn.caijiajia.customercenter.customer.po.CustomerEducationInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 客户学历信息持久层
 *
 * @author 付晓飞
 * @date 2024/6/27 下午8:13
 */
@Repository
public class CustomerEducationInfoRepo  extends BaseRepository<CustomerEducationInfo, CustomerEducationInfoMapper> {

    /**
     * 查询用户所有地址，并根据id倒序排序
     *
     * @param uid     用户id
     * @param channel 渠道
     * @return 地址列表
     */
    public List<CustomerEducationInfo> findAll(String uid, String channel) {
        Condition<CustomerEducationInfo> condition = new Condition(CustomerEducationInfo.class);
        condition.and().andEqual(CustomerEducationInfo::getUid, uid);
        if (StringUtils.isNotBlank(channel)) {
            condition.and().andEqual(CustomerEducationInfo::getChannel, channel);
        }
        Hints<CustomerEducationInfo> hints = new Hints<CustomerEducationInfo>().addSort("id", Direction.DESC);
        return findAllByConditionHints(condition, hints);
    }

    /**
     * 删除所有教育信息
     *
     * @param uid 用户id
     */
    public void deleteAll(String uid) {
        Condition<CustomerEducationInfo> condition = new Condition(CustomerEducationInfo.class);
        condition.and().andEqual(CustomerEducationInfo::getUid, uid);
        delete(condition);
    }
}
