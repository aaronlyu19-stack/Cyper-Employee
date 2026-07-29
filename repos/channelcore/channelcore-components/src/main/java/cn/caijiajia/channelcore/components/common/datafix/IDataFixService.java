package cn.caijiajia.channelcore.components.common.datafix;


import cn.caijiajia.channelcore.components.common.datamigrate.enums.TaskType;
import cn.caijiajia.channelcore.repository.entity.DataMigrateDetail;

/**
 * <pre>
 * 数据修复服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/30
 */
public interface IDataFixService {

    /**
     * 执行数据修复
     *
     * @param dataMigrateDetail dataMigrateDetail
     */
    void doFix(DataMigrateDetail dataMigrateDetail);

    /**
     * 获取任务类型
     *
     * @return 任务类型
     */
    TaskType getTaskType();
}
