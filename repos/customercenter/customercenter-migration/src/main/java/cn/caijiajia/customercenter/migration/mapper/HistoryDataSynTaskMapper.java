package cn.caijiajia.customercenter.migration.mapper;

import cn.caijiajia.customercenter.migration.po.HistoryDataSynTask;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * 历史数据同步任务表 Mapper
 *
 * @author 付晓飞
 * @date 2024/6/20 7:31 下午
 */
@Repository
public interface HistoryDataSynTaskMapper extends BaseMapper<HistoryDataSynTask> {

    /**
     * 根据数据类型查询最大id
     *
     * @param dataType 数据类型
     * @return 最大id
     */
    @Select("select max(max_id) from history_data_syn_task where data_type = #{dataType}")
    Long queryMaxIdByDataType(String dataType);
}
