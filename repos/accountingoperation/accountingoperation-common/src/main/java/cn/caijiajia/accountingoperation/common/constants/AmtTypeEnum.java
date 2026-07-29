package cn.caijiajia.accountingoperation.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Author: Xia Yu
 * @Description:
 * @Date:Create: in 2024/1/26 18:23
 */
@Getter
@AllArgsConstructor
public enum AmtTypeEnum {

    SCHD_AMT("应还金额"),
    SCHD_TOT_AMT("应还总金额"),
    REFUND_AMT("退货金额"),
    PAID_AMT("已还金额"),
    UNPAID_AMT("未还金额"),
    ADJ_AMT("调整金额"),
    COUPON_AMT("优惠金额"),
    WAV_AMT("减免金额"),
    SCHD_TOT_REBATE_AMT("应返现金额"),
    LEFT_REBATE_AMT("未返现金额"),
    REBATED_AMT("已返现金额"),
    ORIG_SCHD_AMT("原始放款金额"),
    ORIG_REBATE_AMT("原始返现金额"),
    ;
    private String desc;

}
