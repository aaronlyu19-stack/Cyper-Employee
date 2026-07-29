package cn.caijiajia.fundcore.enums.fundtransflow;

import lombok.NoArgsConstructor;
/**
 * @desc ：资金交易流程状态
 * @auth ：majc
 * @date ：2024/1/26
 **/
@NoArgsConstructor
public enum FundTransFLowStatusEnum {

    /**
     * 开始
     */
    START,

    /**
     * 处理中
     */
    PROCESS,

    /**
     * 流程结束
     */
    DONE,

    /**
     * 流程异常
     */
    ERROR,
    ;
}
