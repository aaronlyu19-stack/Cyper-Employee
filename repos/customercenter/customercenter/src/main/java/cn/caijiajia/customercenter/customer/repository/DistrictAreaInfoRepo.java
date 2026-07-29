package cn.caijiajia.customercenter.customer.repository;

import cn.caijiajia.customercenter.customer.mapper.DistrictAreaInfoMapper;
import cn.caijiajia.customercenter.customer.po.DistrictAreaInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 行政区地址信息的数据操作类
 *
 * @author 黄士民
 * @date 2024/5/14 11:27
 */
@Repository
public class DistrictAreaInfoRepo extends BaseRepository<DistrictAreaInfo, DistrictAreaInfoMapper> {

    /**
     * 查找所有的行政区记录信息
     *
     * @return 返回所有的记录
     */
    public List<DistrictAreaInfo> findAllDistrictAreaInfos() {
        Condition<DistrictAreaInfo> condition = new Condition<>(DistrictAreaInfo.class);
        condition.and().andEqual(DistrictAreaInfo::getIsDeleted, "0");
        return findAllByCondition(condition);
    }

}
