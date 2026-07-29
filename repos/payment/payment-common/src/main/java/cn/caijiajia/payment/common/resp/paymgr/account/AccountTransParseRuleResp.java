package cn.caijiajia.payment.common.resp.paymgr.account;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigBo;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 非CBS银行流水标准化转换规则
 */
@Data
@ApiModel(value = "非CBS银行流水标准化转换规则")
public class AccountTransParseRuleResp {

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private String ruleId;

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
     * 状态
     */
    @ApiModelProperty(value = "状态")
    private String status;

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

    /**
     * 银行流水号排序规则,DESC-降序，ASC-升序
     */
    @ApiModelProperty(value = "银行流水号排序规则,DESC-降序，ASC-升序")
    private BankSerialNumberSortEnum bankSerialNumberSort;

    @ApiModelProperty(value = "银行流水号")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping bankSerialNumber;

    @ApiModelProperty(value = "银行卡号")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping bankCardNo;

    /**
     * 银行交易时间
     */
    @ApiModelProperty(value = "银行交易时间")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping bankTransactionDate;

    /**
     * 发生金额
     */
    @ApiModelProperty(value = "发生金额")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping incurredAmount;

    /**
     * 借贷类型
     */
    @ApiModelProperty(value = "借贷类型")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping loanType;

    /**
     * 余额
     */
    @ApiModelProperty(value = "余额")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping accountBalance;

    /**
     * 用途
     */
    @ApiModelProperty(value = "用途")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping purpose;

    /**
     * 摘要
     */
    @ApiModelProperty(value = "摘要")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping digest;

    /**
     * 对方账号
     */
    @ApiModelProperty(value = "对方账号")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping oppositeAccount;

    /**
     * 对方名称
     */
    @ApiModelProperty(value = "对方名称")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping oppositeName;

    /**
     * 对方户行
     */
    @ApiModelProperty(value = "对方户行")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping oppositeOpeningBank;

    /**
     * 起息日
     */
    @ApiModelProperty(value = "起息日")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping valueDate;

    /**
     * 交易代码
     */
    @ApiModelProperty(value = "交易代码")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping transactionCode;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private AccountTransInfoImportRuleConfigBo.ColumnsMapping currency;

}
