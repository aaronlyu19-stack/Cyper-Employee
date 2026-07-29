package cn.caijiajia.channelcore.components.common.datamigrate.enums;

/**
 * <pre>
 * 数据迁移明细处理状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/1/5
 */
public enum DataMigrateDetailStatus {
    /**
     * 初始化
     */
    INIT,
    /**
     * 处理中
     */
    PROCESSING,
    /**
     * 已同步
     */
    SYNC,
    /**
     * 同步成功
     */
    SUCCESS,
    /**
     * 同步失败
     */
    FAILED,
    /**
     * 忽略
     */
    IGNORE
}
