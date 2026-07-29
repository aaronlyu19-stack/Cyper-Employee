package cn.caijiajia.loancore.loancorebatch.context;

import lombok.Getter;
import lombok.Setter;

/**
 * 账务回灌重试上下文
 *
 * @author wangzhicheng
 **/
@Getter
@Setter
public class LoanRechargeRetryContext {
    /**
     * 批次号
     */
    private String batchNo;
    /**
     * 删除标识
     * Y：文件明细清批重跑
     * N：重置文件处理状态
     */
    private String deleteFlag;

    /**
     * 原文件处理状态
     */
    private String sourceStatus;

    /**
     * 文件来源
     */
    private String source;

    /**
     * 批次号后缀
     */
    private String batchNoSuffix;
}
