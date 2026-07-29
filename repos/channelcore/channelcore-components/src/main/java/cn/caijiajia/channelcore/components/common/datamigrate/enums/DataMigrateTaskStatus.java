package cn.caijiajia.channelcore.components.common.datamigrate.enums;

/**
 * <pre>
 * 数据迁移任务执行状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/5
 */
public enum DataMigrateTaskStatus {
    /**
     * 初始化
     */
    INIT,
    /**
     * 同步处理中
     */
    PROCESSING,
    /**
     * 同步成功
     */
    SUCCESS,
    /**
     * 同步失败
     */
    FAILED
}
