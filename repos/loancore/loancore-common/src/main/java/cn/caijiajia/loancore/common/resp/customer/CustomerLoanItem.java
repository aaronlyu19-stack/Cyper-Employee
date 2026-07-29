package cn.caijiajia.loancore.common.resp.customer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 对客借据
 * @author zfl
 * @date 2025/3/26 21:18
 */
@Getter
@Setter
@ApiModel("对客借据")
@Accessors(chain = true)
public class CustomerLoanItem {
    @ApiModelProperty(value = "机构编码")
    private String org;

    @ApiModelProperty(value = "借据编号")
    private String billNo;

    @ApiModelProperty(value = "外部借据号")
    private String outBillNo;

    @ApiModelProperty(value = "借款账户编号")
    private String accountNo;

    @ApiModelProperty(value = "客户全局唯一标识")
    private String uid;

    @ApiModelProperty(value = "客户业务编号")
    private String customerNo;

    @ApiModelProperty(value = "外部业务订单号")
    private String exBizOrderId;

    @ApiModelProperty(value = "金融产品代码")
    private String productCd;

    @ApiModelProperty(value = "产品子类代码")
    private String productSubCd;

    @ApiModelProperty(value = "资金方编码")
    private String bank;

    @ApiModelProperty(value = "资产唯一编码")
    private String assetId;

    @ApiModelProperty(value = "业务渠道来源")
    private String channel;
    //endregion

    //region 贷款要素
    @ApiModelProperty(value = "借据总期数（如12期）")
    private Integer loanTerm;

    @ApiModelProperty(value = "贷款本金金额（单位：分）")
    private Integer loanPrin;

    @ApiModelProperty(value = "还款方式（等额本息/先息后本）")
    private String repayMethod;

    @ApiModelProperty(value = "放款日期（起息日）")
    private Date withdrawDate;

    @ApiModelProperty(value = "借据当前状态")
    private String loanStatus;

    @ApiModelProperty(value = "借据状态历史记录")
    private String loanStatusHst;

    @ApiModelProperty(value = "结清时间")
    private Date paidOutTime;

    @ApiModelProperty(value = "担保模式（INDEPENDENT/UNION）")
    private String guaranteeModel;

    @ApiModelProperty(value = "担保方案编码")
    private String guaranteeCode;

    @ApiModelProperty(value = "担保机构编码")
    private String guaranteeCompanyCode;

    @ApiModelProperty(value = "是否反担保（Y/N）")
    private String reverseGuarantee;

    @ApiModelProperty(value = "反担保机构编码")
    private String reverseGuaranteeCompany;

    @ApiModelProperty(value = "是否再担保（Y/N）")
    private String againGuarantee;

    @ApiModelProperty(value = "再担保机构编码")
    private String againGuaranteeCompany;

    @ApiModelProperty(value = "助贷机构编码")
    private String collaborativeEntity;
    //endregion

    //region 风险定价
    @ApiModelProperty(value = "客户风险定价利率（百分比）")
    private BigDecimal riskIntRate;

    @ApiModelProperty(value = "优惠券信息")
    private String coupInfo;

    @ApiModelProperty(value = "资金方成本利率（百分比）")
    private BigDecimal fundCostIntRate;
    //endregion

    //region 还款记录
    @ApiModelProperty(value = "已还本金金额")
    private Integer paidPrin;

    @ApiModelProperty(value = "已还利息金额")
    private Integer paidInt;

    @ApiModelProperty(value = "已还罚息金额")
    private Integer paidPen;

    @ApiModelProperty(value = "已还担保费金额")
    private Integer paidGuaranteeFee;

    @ApiModelProperty(value = "已还提前结清手续费")
    private Integer paidPreFee;

    @ApiModelProperty(value = "累计已还金额")
    private Integer paidAmt;

    @ApiModelProperty(value = "提前结清减免金额")
    private Integer settWavAmt;

    @ApiModelProperty(value = "当次实际退款金额")
    private Integer currRefundAmt;

    @ApiModelProperty(value = "累计应退款金额")
    private Integer schRefundAmt;

    @ApiModelProperty(value = "累计实退金额")
    private Integer totRefundAmt;

    @ApiModelProperty(value = "累计补偿退款金额")
    private Integer totCompensateRefund;
    //endregion

    //region 逾期相关
    @ApiModelProperty(value = "溢缴款金额")
    private Integer depositBal;

    @ApiModelProperty(value = "逾期阶段")
    private String overDueStage;

    @ApiModelProperty(value = "日终逾期阶段")
    private String cutOverDueStage;

    @ApiModelProperty(value = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "担保费金额")
    private Integer guaranteeFee;

    @ApiModelProperty(value = "当前还款期数")
    private Integer termNo;

    @ApiModelProperty(value = "已还清期数")
    private Integer paidOutTermNo;

    //region 时间参数
    @ApiModelProperty(value = "上次计提日期")
    private Date lastAcctingDate;

    @ApiModelProperty(value = "业务发生日期")
    private Date setupDate;

    @ApiModelProperty(value = "退货金额")
    private Integer returnAmt;

    @ApiModelProperty(value = "退货笔数")
    private Integer returnCnt;

    @ApiModelProperty(value = "基准利率单位")
    private String intRatePeriod;

    @ApiModelProperty(value = "协议利率")
    private BigDecimal intRate;

    @ApiModelProperty(value = "罚息计息基数")
    private String penRadix;

    @ApiModelProperty(value = "罚息利率单位")
    private String penRatePeriod;

    @ApiModelProperty(value = "罚息利率")
    private BigDecimal penRate;
    //endregion

    //region 补充信息
    @ApiModelProperty(value = "全部退货标识")
    private String fullRefundInd;

    @ApiModelProperty(value = "未还总金额")
    private Integer unpaidAmt;

    @ApiModelProperty(value = "上次结息时间")
    private Date lastSettleDate;

    @ApiModelProperty(value = "上次结息后已还利息")
    private Integer lastSettlePaidInt;

    @ApiModelProperty(value = "上次结息后已还担保费")
    private Integer lastSettlePaidGuarFee;

    @ApiModelProperty(value = "子成分字段类型")
    private String subComponentType;

    @ApiModelProperty(value = "还款方式参数")
    private String repayMethodParameterNo;

    @ApiModelProperty(value = "账单日参数")
    private String stmtRepayDateParameterNo;

    @ApiModelProperty(value = "还款日月末参数")
    private String mappingRepayDateParameterNo;

    @ApiModelProperty(value = "调整还款日参数")
    private String adjustRepayDateParameterNo;

    @ApiModelProperty(value = "保费参数")
    private String guaranteeParameterNo;

    @ApiModelProperty(value = "双保费参数")
    private String doubleGuaranteeParameterNo;

    @ApiModelProperty(value = "罚息参数")
    private String penParameterNo;

    @ApiModelProperty(value = "利率参数")
    private String rateParameterNo;

    @ApiModelProperty(value = "灵活还款参数")
    private String freeRepayParameterNo;

    @ApiModelProperty(value = "贷款用途")
    private String purpose;

    @ApiModelProperty(value = "是否联合贷款")
    private String isJointLoan;

    @ApiModelProperty(value = "五级分类")
    private String fiveTier;

    @ApiModelProperty(value = "自动五级分类")
    private String fiveTierAuto;

    @ApiModelProperty(value = "人工五级分类")
    private String fiveTierManual;

    @ApiModelProperty(value = "借款卡ID")
    private String bankCardId;

    @ApiModelProperty(value = "业务类型")
    private String businessType;
    @ApiModelProperty(value = "分期信息")
    private List<CustomerTermItem> customerTermItems;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updatedAt;
}
