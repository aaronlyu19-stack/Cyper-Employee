package cn.caijiajia.repayengine.common.vo;

import cn.caijiajia.loan.common.bo.RepayDetailBo;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.PayType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2019-04-14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeductBillVo {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("还款申请流水号「repayengine生成」")
    private String repayApplyNo;

    @ApiModelProperty("拆分还款单流水号「repayengine生成」")
    private String repaymentBillNo;

    @ApiModelProperty("扣款流水号「repayengine生成」")
    private String deductBillNo;

    @ApiModelProperty("支付渠道或资金方")
    private String payChannel;

    @ApiModelProperty("支付方式")
    private PayType payType;

    @ApiModelProperty("扣款渠道")
    private String repayChannel;

    @ApiModelProperty("待扣款金额")
    private Integer deductAmount;

    @ApiModelProperty("真实扣款金额")
    private Integer realDeductAmount;

    @ApiModelProperty("入账流水号")
    private String incomeSerialNo;

    @ApiModelProperty("当前扣款状态")
    private DeductStatus deductStatus;

    @ApiModelProperty("扣款状态描述")
    private String deductDesc;

    @ApiModelProperty("借款资金方")
    private String assetBank;

    @ApiModelProperty("关联业务序号，默认为0，有关联关系时为：1，2，3 ...")
    private Integer deductSeqNo;

    @ApiModelProperty("原始失败原因")
    private String rawMsg;

    @ApiModelProperty("扣款订单类型")
    private String deductBillType;

    @ApiModelProperty("还款入账明细")
    private List<RepayDetailBo.RepayDetailPlan> repayDetailList;

    /**
     * 根据PayType的不同，该字段有不同的含义，如：<br />
     * <blockquote>
     * 卡支付：cardNo<br />
     * 微信支付：payment的支付流水号<br />
     * 溢缴款支付：溢缴款账户accountNo<br />
     * </blockquote>
     */
    @ApiModelProperty("支付方式号码")
    private String payInstrumentNo;

    @ApiModelProperty("订单列表")
    private List<String> stageOrderNoList;

    @ApiModelProperty("订单分期列表")
    private List<String> stagePlanNoList;

    @ApiModelProperty("失败code，仅失败时有效")
    private String standardCode;

    @ApiModelProperty("标准话术，策略输出，仅扣款失败时有效")
    private String standardMessage;

    @ApiModelProperty("资产类型")
    private String assetType;

    @ApiModelProperty("创建时间")
    private Date createAt;

    @ApiModelProperty("更新时间")
    private Date updateAt;

    @ApiModelProperty("数禾支付流水号")
    private String merchSerial;

    @ApiModelProperty("商户号")
    private String merchId;
}
