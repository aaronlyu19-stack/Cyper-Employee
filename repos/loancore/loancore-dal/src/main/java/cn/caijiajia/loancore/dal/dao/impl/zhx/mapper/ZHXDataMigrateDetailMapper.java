package cn.caijiajia.loancore.dal.dao.impl.zhx.mapper;

import cn.caijiajia.loancore.dal.dao.impl.zhx.po.DataMigrateDetailPo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 数据迁移详情表
 *
 * @author zfl
 * @date 2025/3/16 15:16
 */
public interface ZHXDataMigrateDetailMapper extends BizBaseMapper<DataMigrateDetailPo> {

    /**
     * 根据任务ID和状态查询数据迁移详情
     *
     * @param taskIds       任务ID
     * @param detailStatus  状态
     * @param shardingTotal 分片总数
     * @param shardingItem  分片序号
     * @param limit         查询条数
     * @return 数据迁移详情
     */
    List<DataMigrateDetailPo> selectDataMigrateDetail(@Param("taskIds") List<Long> taskIds,
                                                        @Param("handleStatus") String detailStatus,
                                                        @Param("shardingTotal") Integer shardingTotal,
                                                        @Param("shardingItem") Integer shardingItem,
                                                        @Param("limit") Integer limit);
}
