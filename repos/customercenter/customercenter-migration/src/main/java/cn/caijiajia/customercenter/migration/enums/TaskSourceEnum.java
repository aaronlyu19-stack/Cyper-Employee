package cn.caijiajia.customercenter.migration.enums;

import lombok.Getter;

/**
 * 任务来源枚举
 *
 * @author 付晓飞
 * @date 2024/7/3 下午4:05
 */
@Getter
public enum TaskSourceEnum {

    HISTORY_PROCESS_ERROR("历史数据处理异常"),
    MQ_INCREMENT("消息增量"),
    BIN_LOG_INCREMENT("MySQL变更更新"),
    DATA_COMPARE_ERROR("对数异常"),
    ;

    TaskSourceEnum(String desc) {
        this.desc = desc;
    }

    /**
     * 描述
     */
    private final String desc;

}
