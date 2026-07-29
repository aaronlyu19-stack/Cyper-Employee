package cn.caijiajia.payment.common.resp.paymgr.account;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 银行流水信息
 */
@Data
@ApiModel(value = "银行流水信息")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransInfoResp {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private long id;

    /**
     * 银行编号
     */
    @ApiModelProperty(value = "银行编号")
    private String bankCode;

    /**
     * 银行名称
     */
    @ApiModelProperty(value = "银行名称")
    private String bankName;

    /**
     * 银行流水号
     */
    @ApiModelProperty(value = "银行流水号")
    private String bankSerialNumber;

    /**
     * 银行卡号
     */
    @ApiModelProperty(value = "银行卡号")
    private String bankCardNo;

    /**
     * 银行交易时间
     */
    @ApiModelProperty(value = "银行交易时间")
    private Date bankTransactionDate;

    /**
     * 发生金额
     */
    @ApiModelProperty(value = "发生金额")
    private Long incurredAmount;

    /**
     * 借贷类型
     */
    @ApiModelProperty(value = "借贷类型")
    private String loanType;

    /**
     * 借贷类型描述
     */
    @ApiModelProperty(value = "借贷类型描述")
    private String loanTypeDesc;

    /**
     * 余额
     */
    @ApiModelProperty(value = "余额")
    private Long accountBalance;

    /**
     * 用途
     */
    @ApiModelProperty(value = "用途")
    private String purpose;

    /**
     * 摘要
     */
    @ApiModelProperty(value = "摘要")
    private String digest;

    /**
     * 对方账号
     */
    @ApiModelProperty(value = "对方账号")
    private String oppositeAccount;

    /**
     * 对方名称
     */
    @ApiModelProperty(value = "对方名称")
    private String oppositeName;

    /**
     * 起息日
     */
    @ApiModelProperty(value = "起息日")
    private Date valueDate;

    /**
     * 交易代码
     */
    @ApiModelProperty(value = "交易代码")
    private String transactionCode;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 规则创建时间
     */
    @ApiModelProperty(value = "规则创建时间")
    private Date createdAt;

    /**
     * 规则创建人
     */
    @ApiModelProperty(value = "规则创建人")
    private Date createdBy;

    /**
     * 规则更新人
     */
    @ApiModelProperty(value = "规则更新人")
    private Date updateBy;

}
