package cn.caijiajia.loancore.common.resp.fund;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 资方借据
 *
 * @author zfl
 * @date 2025/3/21 14:57
 */
@Getter
@Setter
@ApiModel("资方借据")
@Accessors(chain = true)
public class FundLoanItem {
    /**
     * 客户编号
     */
    @ApiModelProperty(value = "客户唯一业务标识")
    private String uid;

    /**
     * 机构编号
     */
    @ApiModelProperty(value = "业务所属机构编码")
    private String org;

    /**
     * 借据编号
     */
    @ApiModelProperty(value = "主借款协议唯一标识")
    private String billNo;

    /**
     * 外部借据号
     */
    @ApiModelProperty(value = "外部系统借据编号")
    private String outBillNo;

    /**
     * 资方订单号
     */
    @ApiModelProperty(value = "资金方内部订单号")
    private String loanReceiptNo;


    /**
     * 外部业务订单号
     */
    @ApiModelProperty(value = "第三方平台业务订单号")
    private String exBizOrderId;

    /**
     * 产品代码
     */
    @ApiModelProperty(value = "金融产品基础代码")
    private String productCd;

    /**
     * 资金方
     */
    @ApiModelProperty(value = "资金提供方编码")
    private String bank;

    /**
     * 资产
     */
    @ApiModelProperty(value = "资产唯一编码")
    private String assetId;

    /**
     * 渠道
     */
    @ApiModelProperty(value = "业务渠道来源编码")
    private String channel;

    /**
     * 借据总期数
     */
    @ApiModelProperty(value = "贷款总期数（如12期）")
    private Integer loanTerm;

    /**
     * 借据本金
     */
    @ApiModelProperty(value = "贷款本金金额")
    private Integer loanPrin;

    /**
     * 放款日期（起息日）
     */
    @ApiModelProperty(value = "资金实际发放日期")
    private Date withdrawDate;

    /**
     * 借据状态
     */
    @ApiModelProperty(value = "贷款状态")
    private String loanStatus;

    /**
     * 结清日期
     */
    @ApiModelProperty(value = "全额结清时间")
    private Date paidOutTime;

    /**
     * 担保模式 ：INDEPENDENT（独立担保），UNION（联合担保）
     */
    @ApiModelProperty(value = "担保方式枚举值")
    private String guaranteeModel;

    /**
     * 担保编码
     */
    @ApiModelProperty(value = "担保方案编码")
    private String guaranteeCode;

    /**
     * 担保公司
     */
    @ApiModelProperty(value = "担保机构编码")
    private String guaranteeCompanyCode;

    /**
     * 是否反担保
     */
    private String reverseGuarantee;

    /**
     * 反担保公司
     */
    private String reverseGuaranteeCompany;

    /**
     * 是否再担保
     */
    @ApiModelProperty(value = "是否需要再担保（N，Y）")
    private String againGuarantee;

    /**
     * 再担保公司
     */
    @ApiModelProperty(value = "再担保机构编码")
    private String againGuaranteeCompany;

    /**
     * 助贷主体
     */
    @ApiModelProperty(value = "协助放贷机构编码")
    private String collaborativeEntity;

    /**
     * 资金方成本利率(保费切线)
     */
    @ApiModelProperty(value = "资金方成本利率（小数形式，5.85%）")
    private BigDecimal fundCostIntRate;

    /**
     * 贷款用途
     */
    @ApiModelProperty(value = "贷款资金用途编码")
    private String purpose;

    /**
     * 是否联合贷款
     */
    @ApiModelProperty(value = "是否为联合贷款（Y/N）")
    private String isJointLoan;

    /**
     * 五级分类
     */
    @ApiModelProperty(value = "贷款五级分类（正常/关注/次级/可疑/损失）")
    private String fiveTier;

    /**
     * 自动五级分类
     */
    @ApiModelProperty(value = "系统自动评定的五级分类")
    private String fiveTierAuto;

    /**
     * 人工五级分类
     */
    @ApiModelProperty(value = "人工复核后的五级分类")
    private String fiveTierManual;

    /**
     * 借款卡id
     */
    @ApiModelProperty(value = "借款人关联银行卡编号")
    private String bankCardId;

    /**
     * 资方子借据
     */
    @ApiModelProperty(value = "资方借据")
    private List<FundTermItem> termItems;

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
