package cn.caijiajia.lendengine.constant;

import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @auther: HAN DIAN
 * @createTime: 2022年07月27日2:26 下午
 * @Description: 订单状态修复
 */
@Getter
@AllArgsConstructor
public enum RepairTypeEnum {

    SUCCESS_TO_FAILED(StageOrderStatus.LENDING.name(), TransResultStatus.FAILED.name(), TransResultStatus.FAILED.name(), LendApplyStatus.lendFailed),
    FAILED_TO_SUCCESS(TransResultStatus.FAILED.name(), StageOrderStatus.LENDING.name(), TransResultStatus.SUCCESS.name(), LendApplyStatus.lent),
    FAILED_TO_PAYOFF(TransResultStatus.FAILED.name(), StageOrderStatus.PAY_OFF.name(), StageOrderStatus.PAY_OFF.name(), LendApplyStatus.payoff),
    SUCCESS_TO_PAYOFF(StageOrderStatus.LENDING.name(), StageOrderStatus.PAY_OFF.name(), StageOrderStatus.PAY_OFF.name(), LendApplyStatus.payoff),


    ;

    /**
     * 原状态（资金）
     */
    private String srcStatus;

    /**
     * 修复成后状态（资金）
     */
    private String status;

    /**
     * 结果查询状态（资金）
     */
    private String queryResultStatus;

    /**
     * 对应LE的状态
     */
    private LendApplyStatus applyStatus;
}
