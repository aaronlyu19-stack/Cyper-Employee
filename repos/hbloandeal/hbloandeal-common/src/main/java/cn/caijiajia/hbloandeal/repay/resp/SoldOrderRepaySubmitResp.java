package cn.caijiajia.hbloandeal.repay.resp;

import cn.caijiajia.hbloandeal.common.bo.ItemVo;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayResultButton;
import cn.caijiajia.hbloandeal.repay.bo.RepayResultWaitingTimeInfo;
import lombok.*;

import java.util.List;

/**
 * 出让订单还款提交返回（复用前端现有还款结果页组件）
 *
 * @author hh~~
 * @date 2026-03-16
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SoldOrderRepaySubmitResp {

    /**
     * 还款状态: REPAY_PAYING / REPAY_SUCCESS / REPAY_FAILED
     */
    private String status;

    /**
     * 还款日志ID（repayengine 返回的 repayApplyNo），前端用于轮询结果
     */
    private String repayLogId;

    /**
     * 结果页描述文案
     */
    private String describe;

    /**
     * 结果页底部按钮列表（复用现有 RepayResultButton）
     */
    private List<RepayResultButton> buttonInfo;

    /**
     * 还款结果详情（复用 ItemVo 渲染）
     */
    private RepayResultInfo repayResultInfo;

    /**
     * 等待倒计时信息（复用现有 RepayResultWaitingTimeInfo）
     */
    private RepayResultWaitingTimeInfo repayResultWaitingTimeInfo;

    /**
     * 还款结果详情（含金额、订单、方式等分组信息）
     */
    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RepayResultInfo {

        /**
         * 还款总额明细
         */
        private List<ItemVo> repayAmountDetailItemList;

        /**
         * 还款金额项
         */
        private List<ItemVo> repayAmountItemList;

        /**
         * 还款订单信息
         */
        private List<ItemVo> repayOrderInfoList;

        /**
         * 还款方式信息（含银行卡图标、描述等）
         */
        private List<ItemVo> repayWayInfoList;
    }
}
