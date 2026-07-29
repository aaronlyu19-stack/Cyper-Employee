package cn.caijiajia.channelcoreapi.constants.repay;

import lombok.Getter;

/**
 * 融担代扣状态
 *
 * @author liuchenglong
 * @date 2025-10-10 16:31
 */
@Getter
public enum GuaranteeDeductStatus {

    /**
     * 成功
     */
    SUCCESS,
    /**
     * 失败
     */
    FAIL,
    /**
     * 处理中
     */
    PROCESS,
    ;

    /**
     * 是否终态
     *
     * @param guaranteeDeductStatus 融担代扣状态
     * @return true:终态 false:非终态
     */
    public static boolean isTerminalStatus(GuaranteeDeductStatus guaranteeDeductStatus) {
        return SUCCESS.equals(guaranteeDeductStatus) || FAIL.equals(guaranteeDeductStatus);
    }
}
