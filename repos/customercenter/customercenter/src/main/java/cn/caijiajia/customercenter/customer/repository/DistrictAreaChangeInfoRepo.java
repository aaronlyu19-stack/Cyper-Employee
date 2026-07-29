package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.DistrictAreaChangeInfoMapper;
import cn.caijiajia.customercenter.customer.po.DistrictAreaChangeInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 行政区地址变更信息的数据操作类
 *
 * @author 黄士民
 * @date 2024/5/14 11:32
 */
@Repository
public class DistrictAreaChangeInfoRepo extends BaseRepository<DistrictAreaChangeInfo, DistrictAreaChangeInfoMapper> {

    /**
     * 查询所有的行政区变更记录
     *
     * @return 返回所有记录
     */
    public List<DistrictAreaChangeInfo> findAllDistrictAreaChangeInfos() {
        Condition<DistrictAreaChangeInfo> condition = new Condition<>(DistrictAreaChangeInfo.class);
        condition.and().andEqual(DistrictAreaChangeInfo::getIsDeleted, "0");
        return findAllByCondition(condition);
    }
}

