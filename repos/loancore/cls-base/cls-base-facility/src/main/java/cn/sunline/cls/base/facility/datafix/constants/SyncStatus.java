package cn.sunline.cls.base.facility.datafix.constants;

/**
 * 同步状态
 * @author wangzhicheng
 **/
public enum SyncStatus {
    /**
     * 初始化
     */
    INIT,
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
    IGNORE,
    /**
     * 待重试
     */
    RETRY
}
