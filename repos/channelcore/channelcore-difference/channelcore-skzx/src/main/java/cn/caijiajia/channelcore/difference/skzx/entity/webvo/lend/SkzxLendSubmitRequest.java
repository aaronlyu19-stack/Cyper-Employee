package cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend;

import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import lombok.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author wuxiaoxing
 * @date 2022/12/12 16:44
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SkzxLendSubmitRequest extends RestFulRequestBody {
    private static final long serialVersionUID = -8593240562096130726L;
    /**
     * 用户 ID
     * 智信引擎分配的合作方用户 ID
     */
    @NotBlank(message = "用户ID必填")
    private String userId;

    /**
     * 申请单号
     * 同入参 申请单号
     */
    @NotBlank(message = "申请单号必填")
    private String loanApplyNo;

    /**
     * 权益申请号
     * 由权益业务发起的借款申请时必填， 其他情况为 null
     */
    private String vipNo;

    /**
     * 提现时间
     * 格式： yyyyMMddHHmmss
     */
    @NotBlank(message = "提现时间必填")
    private String loanTime;

    /**
     * 合作方借款流水
     * 合作方内部借款申请单号
     */
    @NotBlank(message = "授信号必填")
    private String partnerCreditNo;

    /**
     * 提现产品
     * 合作方提供,用于区分合作方内部产品线
     */
    @NotBlank(message = "提现产品必填")
    private String productCode;

    /**
     * 提现金额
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
     * 00-等额本金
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

    /**
     * 身份证OCR
     */
    private IdCardOcrInfo idCardOcrInfo;

    /**
     * 地理位置信息
     */
    private GeoInfo geoInfo;

    /**
     * 借款相关协议签署时间
     * 必填
     * 格式： yyyyMMddHHmmss
     */
    @NotBlank(message = "协议签署时间必填")
    private String agreementTime;

    private String partner;

    /**
     * 用户勾选标识
     * OB:新模式 -- 勾选权益
     * OP:传统模式 -- 不勾选权益
     */
    private String checkModel;
}
