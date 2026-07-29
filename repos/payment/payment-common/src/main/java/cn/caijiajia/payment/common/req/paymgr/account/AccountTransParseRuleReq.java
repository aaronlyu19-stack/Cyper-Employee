package cn.caijiajia.payment.common.req.paymgr.account;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 非CBS银行流水标准化转换规则
 */
@Data
@ApiModel(value = "非CBS银行流水标准化转换规则")
public class AccountTransParseRuleReq {

    /**
     * 规则id
     */
    @ApiModelProperty(value = "规则id")
    private String ruleId;

    /**
     * 规则类型
     */
    @ApiModelProperty(value = "规则类型")
    private AccountTransInfoImportRuleTypeEnum ruleTypeEnum = AccountTransInfoImportRuleTypeEnum.BANK;

    /**
     * 主键, 此字段有值则为更新
     */
    @ApiModelProperty(value = "银行编码不能为空")
    @NotBlank(message = "银行编码不能为空")
    private String bankCode;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态")
    @NotNull(message = "状态不能为空")
    private AccountTransInfoImportRuleStatusEnum statusEnum;

    /**
     * 银行流水号排序规则,DESC-降序，ASC-升序
     */
    @ApiModelProperty(value = "银行流水号排序规则,DESC-降序，ASC-升序")
    private BankSerialNumberSortEnum bankSerialNumberSort;

    /**
     * 银行流水号
     */
    @ApiModelProperty(value = "银行流水号")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping bankSerialNumber;

    /**
     * 银行卡号
     */
    @ApiModelProperty(value = "银行卡号")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping bankCardNo;

    /**
     * 银行交易时间
     */
    @ApiModelProperty(value = "银行交易时间")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping bankTransactionDate;

    /**
     * 发生金额
     */
    @ApiModelProperty(value = "发生金额")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping incurredAmount;

    /**
     * 借贷类型
     */
    @ApiModelProperty(value = "借贷类型")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping loanType;

    /**
     * 余额
     */
    @ApiModelProperty(value = "余额")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping accountBalance;

    /**
     * 用途
     */
    @ApiModelProperty(value = "用途")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping purpose;

    /**
     * 摘要
     */
    @ApiModelProperty(value = "摘要")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping digest;

    /**
     * 对方账号
     */
    @ApiModelProperty(value = "对方账号")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping oppositeAccount;

    /**
     * 对方名称
     */
    @ApiModelProperty(value = "对方名称")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping oppositeName;

    /**
     * 对方户行
     */
    @ApiModelProperty(value = "对方户行")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping oppositeOpeningBank;

    /**
     * 起息日
     */
    @ApiModelProperty(value = "起息日")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping valueDate;

    /**
     * 交易代码
     */
    @ApiModelProperty(value = "交易代码")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping transactionCode;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private AccountTransInfoImportRuleConfigDo.ColumnsMapping currency;

}
