package cn.caijiajia.loancore.common.type;

import lombok.Getter;

/**
 * 回灌文件类型枚举
 *
 * @author wangzhicheng
 **/
@Getter
public enum RechargeFileTypeEnum {
    /**
     * 放款文件
     */
    LEND,
    /**
     * 分期文件
     */
    TERM_PLAN,
    /**
     * 还款文件
     */
    REPAY,
    /**
     * 代偿还款文件
     */
    COMPENSATE
}
