package cn.caijiajia.accountingoperation.common.resp.repayreverse;

import cn.caijiajia.loan.common.resp.repayreverse.AccountTradeResp;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * create date: 2020/11/5
 *
 * @author yuzhimin
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayReverseAccountTradResp {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("客户号")
    private String customerNo;

    /**
     * 账户号
     */
    @ApiModelProperty("账户号")
    private String accountNo;

    /**
     * 交易类型，比如请款，本金调减
     */
    @ApiModelProperty("交易类型")
    private String type;

    /**
     * 交易代码
     */
    @ApiModelProperty("交易代码")
    private String tcCode;

    /**
     * DEBIT_SIDE，借方 ，CREDIT_SIDE,贷方
     */
    @ApiModelProperty("DEBIT_SIDE，借方 ，CREDIT_SIDE,贷方")
    private String direction;

    /**
     * 金额，存正的，展示按direction
     */
    @ApiModelProperty("金额")
    private Integer amount;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    /**
     * 分期订单号
     */
    @ApiModelProperty("分期号")
    private String stageOrderNo;

    /**
     * 来源，SYSTEM,AJUSTMENT....
     */
    @ApiModelProperty("来源")
    private String txSource;

    /**
     * 第几期
     */
    @ApiModelProperty("期数")
    private Integer stageNo;

    /**
     * 总期数
     */
    @ApiModelProperty("总期数")
    private Integer totalStage;

    /**
     * 分期计划号
     */
    @ApiModelProperty("分期计划号")
    private String stagePlanNo;

    /**
     * 资金渠道
     */
    @ApiModelProperty("资金渠道")
    private String fundSource;

    /**
     * 交易时间,有些人工系统会填写
     */
    @ApiModelProperty("交易时间")
    private java.util.Date tradeAt;

    /**
     * 预留1
     */
    @ApiModelProperty("预留1")
    private String rsv1;

    /**
     * 预留2
     */
    @ApiModelProperty("预留2")
    private String rsv2;

    /**
     * 预留3
     */
    @ApiModelProperty("预留3")
    private String rsv3;

    /**
     * 未来日切计入的时间
     */
    @ApiModelProperty("日切计入时间")
    private Date cutDay;

    @ApiModelProperty("TC类型")
    private String tradeType;

    @ApiModelProperty("产品")
    private String product;

    @ApiModelProperty("创建时间")
    private Date createdAt;
    /**
     * 还款方式：批扣、主动、
     */
    @ApiModelProperty("还款方式")
    private String deductType;

    /**
     * 原始 account_trade 表 id
     * 用于校验和幂等
     */
    @ApiModelProperty("account_trade 表 id，用于校验和幂等")
    private Long accountTradeId;

    @ApiModelProperty("还款渠道")
    private String payChannel;

    /**
     * 分期计划所对应的还款状态，如：正常结清、提前结清、逾期结清
     */
    private String status;

    /**
     * 分期结清状态：已结清，已分润
     */
    private String clearingStatus;
}
