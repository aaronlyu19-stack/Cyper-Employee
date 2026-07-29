package cn.caijiajia.loancore.dal.dao;

import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;

import java.util.List;

/**
 * <pre>
 * 同步数据任务相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/5
 */
public interface IDataMigrateDetailDao extends IBaseDao {


    /**
     * 保存同步数据任务
     *
     * @param dataMigrateDetailDO
     */
    void save(DataMigrateDetailDO dataMigrateDetailDO);

    List<DataMigrateDetailDO> queryDataMigrateDetail(List<Long> taskIds, String detailStatus, Integer shardingTotal, Integer shardingItem, Integer limit);

}
