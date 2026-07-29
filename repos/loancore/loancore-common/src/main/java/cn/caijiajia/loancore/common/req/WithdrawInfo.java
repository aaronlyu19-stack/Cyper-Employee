package cn.caijiajia.loancore.common.req;

import cn.caijiajia.loancore.common.bean.JointSubLoanInfo;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * <pre>
 * 放款对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Getter
@Setter
@ApiModel("放款对象")
public class WithdrawInfo {

    /**
     * 订单号
     */
    @ApiModelProperty("订单号")
    @NotBlank(message = "订单号不能为空")
    @JsonProperty
    private String billNo;
    /**
     * 外部平台订单号
     */
    @ApiModelProperty("外部平台订单号")
    @JsonProperty
    private String outBillNo;
    /**
     * 资金订单号
     */
    @ApiModelProperty("资金订单号")
    @JsonProperty
    private String fundBillNo;
    /**
     * 借款时间
     */
    @ApiModelProperty("借款时间")
    @NotNull(message = "借款时间不能为空")
    @JsonProperty
    private Date lendDate;
    /**
     * 放款成功日期
     */
    @ApiModelProperty("放款成功日期")
    @NotNull(message = "放款成功日期不能为空")
    @JsonProperty
    private Date withdrawDate;
    /**
     * 借款本金（分）
     */
    @ApiModelProperty("借款本金（分）")
    @NotNull(message = "借款本金不能为空")
    @JsonProperty
    private Integer loanPrincipal;
    /**
     * 借款期数
     */
    @ApiModelProperty("借款期数")
    @NotNull(message = "借款期数不能为空")
    @JsonProperty
    private Integer loanTerm;
    /**
     * 放款卡id
     */
    @ApiModelProperty("放款卡id")
    // ~ 2025-02-26 因还享花放款卡单，还享花产品bankCardId可为空
//    @NotBlank(message = "放款卡id不能为空")
    @JsonProperty
    private String bankCardId;
    /**
     * 借款用途
     */
    @ApiModelProperty("借款用途")
    @NotBlank(message = "借款用途不能为空")
    @JsonProperty
    private String lendPurpose;
    /**
     * 产品
     */
    @ApiModelProperty(value = "产品")
    @NotBlank(message = "产品不能为空")
    @JsonProperty
    private String productCd;
    /**
     * 客户风险定价(从pricing获取)
     */
    @ApiModelProperty("客户风险定价(从pricing获取)")
    @JsonProperty
    @NotNull(message = "客户风险定价不能为空")
    private BigDecimal riskIntRate;
    /**
     * 外部综合费率（合作方传入的客户综合成本费率）
     */
    @ApiModelProperty("外部综合费率（合作方传入的客户综合成本费率）")
    @JsonProperty
    private BigDecimal externalComprehensiveRate;
    /**
     * 银行
     */
    @ApiModelProperty(value = "银行")
    @JsonProperty
    private String bank;
    /**
     * 资方
     */
    @ApiModelProperty(value = "资方")
    @JsonProperty
    private String assetId;
    /**
     * 渠道
     */
    @ApiModelProperty(value = "渠道")
    @JsonProperty
    private String channel;
    /**
     * 担保公司
     */
    @ApiModelProperty(value = "担保公司")
    @JsonProperty
//    @NotBlank(message = "担保公司不能为空")
    private String guaranteeCompany;
    /**
     * 子担保公司
     */
    @ApiModelProperty(value = "子担保公司")
    @JsonProperty
    private String subGuaranteeCompany;
    /**
     * 首期还款日
     */
    @ApiModelProperty("首期还款日")
    @JsonProperty
    private Date firstRepaymentDate;
    /**
     * 还款方式
     */
    @ApiModelProperty("还款方式")
    @JsonProperty
    private String repayMethod;
    /**
     * 放款周期
     */
    @ApiModelProperty("放款周期")
    @JsonProperty
    private Integer cycleIntervalValue;
    /**
     * 是否为联合贷款
     */
    @ApiModelProperty("是否为联合贷款: 是(Y), 否(N)")
    @JsonProperty
    private String jointLoan;
    /**
     * 是否是灵活还款
     */
    @ApiModelProperty("是否是灵活还款: 是(Y), 否(N)")
    @JsonProperty
    private String freeRepay;
    /**
     * 助贷主体
     */
    @ApiModelProperty("助贷主体: SH、SJ")
    @JsonProperty
    @NotBlank(message = "助贷主体不能为空")
    private String collaborativeEntity;

    @ApiModelProperty("联合贷子借据信息")
    @JsonProperty
    private List<JointSubLoanInfo> jointSubLoanInfoList;
}
