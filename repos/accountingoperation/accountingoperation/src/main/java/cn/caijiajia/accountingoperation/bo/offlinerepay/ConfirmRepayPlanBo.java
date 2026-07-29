package cn.caijiajia.accountingoperation.bo.offlinerepay;

import cn.caijiajia.loan.common.constants.RepayStatusEnum;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.util.List;

/**
 * Date:2019/1/17
 * Time:下午1:36
 *
 * @author:lilongsheng
 */

@Data
@AllArgsConstructor
@NoArgsConstructor

public class ConfirmRepayPlanBo {

    @NotBlank(message = "incomeSerial不能为空")
    private String incomeSerial;

    private Integer amount;

    @NotBlank(message = "lockSerial不能为空")
    private String lockSerial;

    private String thirdMerchNo;

    @NotBlank(message = "uid不能为空")
    private String uid;

    //支付方式：WeChatPay
    private String payType;

    //    @NotBlank(message = "cardNo不能为空")
    private String debitCardNo;

    //如果是小贷的订单就给true，其他情况下给false或者null
    private Boolean focusLoanOrder;

    //只有小贷订单需要这个
    private IncomeReq.PlanInfo incomePlanInfo;

    //小贷订单的还款状态
    private RepayStatusEnum repayStatusEnum;

    @NotBlank(message = "channel不能为空")
    private String channel;

    // 还款成分构成
    private List<ComponentsEnum> repayComponentsEnumList;

    // 提前结清是否调增保费
    private boolean adjustWarrantyFee;

    /**
     * 工单类型
     */
    private String workOrderType;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PlanInfo {
        private String stageOrderNo;
        private Integer stage;
        private Integer totalStage;
    }

    private BankStageOrderBo bankStageOrderBo;
}
