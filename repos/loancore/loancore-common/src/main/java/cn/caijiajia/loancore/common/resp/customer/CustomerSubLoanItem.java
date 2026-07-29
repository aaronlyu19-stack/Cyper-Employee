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
 * @author zfl
 * @date 2025/3/21 18:36
 */
@Getter
@Setter
@ApiModel("对客子借据")
@Accessors(chain = true)
public class CustomerSubLoanItem {
    /**
     * 客户编号
     */
    @ApiModelProperty(value = "业务客户唯一编号")
    private String uid;

    /**
     * 借据编号
     */
    @ApiModelProperty(value = "子借款协议唯一标识")
    private String subBillNo;

    /**
     * 主借据编号
     */
    @ApiModelProperty(value = "主借款协议关联编号")
    private String mainBillNo;

    /**
     * 借据总期数
     */
    @ApiModelProperty(value = "贷款总期数（如12期）")
    private Integer loanTerm;

    /**
     * 借据本金
     */
    @ApiModelProperty(value = "贷款本金金额（单位：分）")
    private Integer loanPrin;

    /**
     * 借据状态
     */
    @ApiModelProperty(value = "贷款状态")
    private String loanStatus;

    /**
     * 结清日期
     */
    @ApiModelProperty(value = "全额结清日期")
    private Date paidOutTime;

    /**
     * 主担保标识
     */
    @ApiModelProperty(value = "主担保机构编码")
    private String mainGuaranteeCompany;

    /**
     * 担保公司
     */
    @ApiModelProperty(value = "担保机构编码")
    private String guaranteeCompanyCode;

    /**
     * 担保比例
     */
    @ApiModelProperty(value = "担保比例（小数形式，60.5%）")
    private BigDecimal guaranteeRate;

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
     * 资金方成本利率
     */
    @ApiModelProperty(value = "资金方成本利率（小数形式，5.85%）")
    private BigDecimal fundCostIntRate;


    /**
     * 对客子分期计划
     */
    @ApiModelProperty(value = "对客子分期计划")
    private List<CustomerSubTermItem> customerSubTermItems;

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
