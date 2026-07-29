package cn.caijiajia.repayengine.service.repaytrial.repository.dto;

import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author liMingLiang
 * @date 2020/5/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayTrialBill {

    /**
     * 还款试算单号
     */
    @NotBlank(message = "repayTrialBillNo 不能为空")
    private String repayTrialBillNo;

    /**
     * 用户uid
     */
    @NotBlank(message = "uid 不能为空")
    private String uid;

    /**
     * 还款申请单号
     */
    @NotBlank(message = "repayApplyNo 不能为空")
    private String repayApplyNo;

    /**
     * 请求借款订单或账期号，有多个时可能不准
     */
    @NotBlank(message = "repayContractNo 不能为空")
    private String repayContractNo;

    /**
     * 还款单号
     */
    @NotBlank(message = "repaymentBillNo 不能为空")
    private String repaymentBillNo;

    /**
     * 还款方式
     */
    @NotNull(message = "repayWay 不能为空")
    private RepayWay repayWay;

    /**
     * 还款类型
     */
    @NotNull(message = "repayCategory 不能为空")
    private RepayCategory repayCategory;

    /**
     * 试算请求
     */
    @NotNull(message = "trialRequest 不能为空")
    private RepayTrialRequest trialRequest;

    /**
     * 提前结清标识
     * 注：只有单订单时，该字段有效
     */
    private Boolean earlySettle;

    /**
     * 试算结果总金额
     */
    @NotNull(message = "trialResultAmount 不能为空")
    private Long trialResultAmount;

    /**
     * 试算还款成分「分期+订单维度」
     */
    @NotNull(message = "trialResultComponent 不能为空")
    private RepayTrialResultComponent trialResultComponent;

    /**
     * 还款试算结果「loan」
     */
    @NotNull(message = "loanTrialResult 不能为空")
    private RepayTrialLoanResult loanTrialResult;

    /**
     * 还款试算结果「bgw」
     */
    @NotNull(message = "bgwTrialResult 不能为空")
    private RepayTrialBgwResult bgwTrialResult;

    /**
     * 扩展信息
     */
    @NotNull(message = "extInfo 不能为空")
    private RepayTrialBillExtend extInfo;
}
