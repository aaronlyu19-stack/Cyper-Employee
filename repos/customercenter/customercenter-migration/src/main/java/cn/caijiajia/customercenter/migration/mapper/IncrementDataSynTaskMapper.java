package cn.caijiajia.customercenter.migration.mapper;

import cn.caijiajia.customercenter.migration.po.IncrementDataSynTask;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.springframework.stereotype.Repository;

/**
 * 增量数据同步任务表 Mapper
 *
 * @author 付晓飞
 * @date 2024/6/20 7:32 下午
 */
@Repository
public interface IncrementDataSynTaskMapper extends BaseMapper<IncrementDataSynTask> {

}
