package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2023/11/16 14:25
 */
@Getter
@AllArgsConstructor
public enum NegotiateRepayTrialTypeEnum {

    AMOUNT("协商金额试算"),
    PLAN("协商还款计划试算");

    private String desc;
}
