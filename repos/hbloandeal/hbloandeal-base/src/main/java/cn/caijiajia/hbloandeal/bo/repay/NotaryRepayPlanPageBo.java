package cn.caijiajia.hbloandeal.bo.repay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 展期还款页面配置
 *
 * @author chenyeting
 * @date 2023/11/23
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotaryRepayPlanPageBo {

    /**
     * 标题
     */
    private String title;

    /**
     * 分期描述 如：第几期
     */
    private String stageDesc;

    /**
     * ￥ 还款金额
     */
    private String repayAmount;

    /**
     * ￥ 当期应还
     */
    private String currentRepayDesc;
    private String currentRepayAmountDesc;

    /**
     * ￥ 当前已还
     */
    private String currentPaidDesc;
    private String currentPaidAmountDesc;

    /**
     * ￥ 当期待还
     */
    private String currentPendingDesc;
    private String currentPendingAmountDesc;

    /**
     * 逾期描述
     */
    private String exceedDesc;

    /**
     * 全部置灰后的提示Toast
     */
    private String allDisabledToast;
}