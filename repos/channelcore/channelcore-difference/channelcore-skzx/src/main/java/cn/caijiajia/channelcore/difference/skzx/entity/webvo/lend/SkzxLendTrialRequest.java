package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 15:42
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxLendTrialRequest extends RestFulRequestBody {
    private static final long serialVersionUID = 9152830696781153896L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    @NotBlank(message = "用户ID必填")
    private String userId;

    /**
     * 申请单号
     * 智信引擎借款申请单号
     */
    @NotBlank(message = "申请单号必填")
    private String loanApplyNo;

    /**
     * 提现时间
     * 格式： yyyyMMddHHmmss
     */
    @NotBlank(message = "提现时间必填")
    private String loanTime;

    /**
     * 授信号
     * 合作方内部授信申请单号
     */
    @NotBlank(message = "授信号必填")
    private String partnerCreditNo;

    /**
     * 提现产品
     * 合作方提供,用于 区分合作方 内部产品线
     */
    @NotBlank(message = "提现产品必填")
    private String productCode;

    /**
     * 提现金额
     * 元
     */
    @NotBlank(message = "提现金额必填")
    private String loanAmt;

    /**
     * 贷款用途
     * 01 装修房屋
     * 02 购置大宗消费品
     * 03 支付教育支出
     * 04 支付医疗支出
     * 05 支付旅游支出
     * 06 支付其他消费款
     */
    @NotBlank(message = "贷款用途必填")
    private String loanPurpose;

    /**
     * 贷款周期
     */
    @NotBlank(message = "贷款周期必填")
    private String term;

    /**
     * 还款方式
     * 00-等额本
     * 01-等额本息
     * 02-先息后本
     * 03-等本等息
     */
    @NotBlank(message = "还款方式必填")
    private String repayMethod;

    /**
     * 合作方优惠券号
     */
    private String partnerCouponNo;

    /**
     * 银行卡信息
     */
    @NotNull(message = "银行卡信息必填")
    @Valid
    private BankCardInfo bankCardInfo;

}
