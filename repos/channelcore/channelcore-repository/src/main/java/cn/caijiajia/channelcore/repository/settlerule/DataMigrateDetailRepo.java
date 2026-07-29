package cn.caijiajia.channelcore.repository.settlerule;


import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;
import cn.caijiajia.channelcore.repository.entity.DataMigrateTask;
import cn.caijiajia.channelcore.repository.mapper.DataMigrateDetailMapper;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dal.jdbc.mybatis.plus.repository.BaseRepository;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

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
        Condition<DataMigrateDetail> condition = new Condition<>(DataMigrateDetail.class);
        condition.and().andIn(DataMigrateDetail::getTaskId, taskIds)
                .andEqual(DataMigrateDetail::getHandleStatus, status);
                // .andEqual(e -> e.getId() % shardingTotal.longValue() , shardingItem.longValue());
        Hints<DataMigrateDetail> hints = new Hints<DataMigrateDetail>().limit(limit);
        return findAllByConditionHints(condition, hints);
    }
}
