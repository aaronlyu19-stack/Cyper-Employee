package cn.caijiajia.loancore.common.type;

/**
 * 任务状态
 *
 * @author wangzhicheng
 * @date 2025-11-17
 **/
public enum TaskStatus {
    /**
     * 初始状态，任务已创建但尚未执行
     */
    INIT,

    /**
     * 成功状态，任务执行成功
     */
    SUCCESS,

    /**
     * 失败状态，任务执行失败
     */
    FAILED,

    /**
     * 忽略状态，任务忽略
     */
    IGNORE,

    /**
     * 重试状态，任务重试
     */
    RETRY
}
