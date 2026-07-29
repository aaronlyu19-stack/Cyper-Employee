package cn.caijiajia.accountingoperation.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.math.BigDecimal;

/**
 * 开票明细 DTO
 *
 * @author wangtaotao
 * @date 2026/04/03
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("开票明细")
public class RepayInvoiceDetailDTO {

    @ApiModelProperty("用户ID")
    private String uid;

    @ApiModelProperty("客户姓名")
    private String cusNam;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("期数")
    private Integer termNo;

    @ApiModelProperty("分期计划号")
    private String termId;

    @ApiModelProperty("资金包ID")
    private String loanAssetId;

    @ApiModelProperty("资金包名称")
    private String assetName;

    @ApiModelProperty("客户还款本金")
    private BigDecimal paidPrin;

    @ApiModelProperty("客户还款利息")
    private BigDecimal paidInt;

    @ApiModelProperty("客户还款担保费")
    private BigDecimal paidGuaranteeFee;

    @ApiModelProperty("已还资产咨询顾问服务费")
    private BigDecimal paidAmcFee;

    @ApiModelProperty("客户还款违约金")
    private BigDecimal paidLateFee;

    @ApiModelProperty("客户还款罚息")
    private BigDecimal paidPen;

    @ApiModelProperty("客户还款提前结清手续费")
    private BigDecimal paidPreFee;

    @ApiModelProperty("客户还款总额")
    private BigDecimal paidAmt;

    @ApiModelProperty("分期结清日期")
    private String paidOutDate;

    @ApiModelProperty("已退款金额")
    private BigDecimal refundAmt;

    @ApiModelProperty("实付资方总金额")
    private BigDecimal actRepTotAmt;

    @ApiModelProperty("实付资方本金")
    private BigDecimal actRepPri;

    @ApiModelProperty("主担保公司担保比例")
    private BigDecimal guaranteeRate;

    // 非联合贷独有字段

    @ApiModelProperty("订单类型")
    private String amc;

    @ApiModelProperty("资方开票主体")
    private String fundName;

    @ApiModelProperty("资方开票金额")
    private BigDecimal bankAmt;

    @ApiModelProperty("联合担保-外部担保开票主体")
    private String uniGuaMainOwner;

    @ApiModelProperty("联合担保-外部担保开票金额")
    private BigDecimal uniGuaMainAmt;

    @ApiModelProperty("联合担保-内部担保开票主体")
    private String uniGuaFollowOwner;

    @ApiModelProperty("联合担保-内部担保开票金额")
    private BigDecimal uniGuaFollowAmt;

    @ApiModelProperty("AMC开票主体")
    private String amcName;

    @ApiModelProperty("AMC开票金额")
    private BigDecimal amcAmt;

    // 联合贷独有字段

    @ApiModelProperty("牵头行（小贷）开票主体")
    private String leadName;

    @ApiModelProperty("牵头行开票金额")
    private BigDecimal leadAmt;

    @ApiModelProperty("联合行开票主体")
    private String fundName2;

    @ApiModelProperty("联合行开票金额")
    private BigDecimal fundAmt;

    // 公共字段

    @ApiModelProperty("独立担保开票主体")
    private String indGuaOwner;

    @ApiModelProperty("独立担保开票金额")
    private BigDecimal indGuaAmt;
}
