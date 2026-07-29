package cn.caijiajia.channelcoreapi.repository;


import cn.caijiajia.channelcoreapi.repository.mapper.DataMigrateDetailMapper;
import cn.caijiajia.channelcoreapi.repository.po.DataMigrateDetail;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 功能描述：数据迁移任务明细仓储
 *
 * @author xiayu
 * @date 2024/8/12 17:31
 */
@Repository
public class DataMigrateDetailRepo extends BaseRepository<DataMigrateDetail, DataMigrateDetailMapper> {

    public List<DataMigrateDetail> queryDataMigrateDetail(String batchNo, String status) {
        Condition<DataMigrateDetail> condition = new Condition<>(DataMigrateDetail.class);
        condition.and().andEqual(DataMigrateDetail::getBatchNo, batchNo)
                .andEqual(DataMigrateDetail::getHandleStatus, status);
        return findAllByCondition(condition);
    }

    public List<DataMigrateDetail> queryDataMigrateDetail(List<Long> taskIds, String status, Integer limit, Integer shardingTotal, Integer shardingItem) {
        return super.baseMapper.queryDataMigrateDetail(taskIds, status, limit, shardingTotal, shardingItem);
    }
}
