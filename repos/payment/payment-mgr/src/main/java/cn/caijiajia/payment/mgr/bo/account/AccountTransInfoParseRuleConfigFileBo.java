package cn.caijiajia.payment.mgr.bo.account;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import cn.caijiajia.payment.util.StringUtil;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 和模板文件【账户交易流水导入规则.xlsx】 表头保持一致，否则解析不到
 */
@Getter
@Setter
@EqualsAndHashCode
public class AccountTransInfoParseRuleConfigFileBo {

    /**
     * 支持的文件后缀
     */
    public static final List<String> SUPPORT_FILE_SUFFIX = Arrays.asList(".xlsx", ".xls");

    /**
     * 银行编号，必填
     */
    @ExcelProperty(value = "*银行名称")
    private String bankCodeName;

    /**
     * *银行交易流水顺序（升序/降序） ，必填
     */
    @ExcelProperty(value = "*银行交易流水顺序（升序/降序）")
    private String bankSerialNumberSort;

    /**
     * 银行卡号 ，必填
     */
    @ExcelProperty(value = "*银行账号")
    private String bankCardNo;

    /**
     * 银行交易日 ，必填
     */
    @ExcelProperty(value = "*银行交易日")
    private String bankTransactionDate;

    /**
     * 银行流水号
     */
    @ExcelProperty(value = "*银行交易流水号")
    private String bankSerialNumber;

    /**
     * 发生金额 ，必填
     */
    @ExcelProperty(value = "*发生额")
    private String incurredAmount;

    /**
     * 借贷类型，必填，枚举值
     */
    @ExcelProperty(value = "*借贷类型")
    private String loanType;

    /**
     * 交易后余额，必填
     */
    @ExcelProperty(value = "*交易后余额")
    private String accountBalance;

    /**
     * 用途
     */
    @ExcelProperty(value = "用途")
    private String purpose;

    /**
     * 摘要
     */
    @ExcelProperty(value = "摘要")
    private String digest;

    /**
     * 对方账号
     */
    @ExcelProperty(value = "对方账号")
    private String oppositeAccount;

    /**
     * 对方名称
     */
    @ExcelProperty(value = "对方户名")
    private String oppositeName;

    /**
     * 对方户行
     */
    @ExcelProperty(value = "对方开户行")
    private String oppositeOpeningBank;

    /**
     * 起息日
     */
    @ExcelProperty(value = "起息日")
    private String valueDate;

    /**
     * 交易代码
     */
    @ExcelProperty(value = "交易代码")
    private String transactionCode;

    /**
     * 币种
     */
    @ExcelProperty(value = "币种")
    private String currency;

    /**
     * 是否需要再次编辑
     * 关键字段映射关系不存在时需要用户重新编辑映射关系
     *
     * @return
     */
    public boolean needAgainEdit() {
        return StringUtils.isAnyBlank(this.getBankCodeName(), this.getBankCardNo(), this.getBankTransactionDate()
                , this.getBankSerialNumberSort(), this.getBankSerialNumber(), this.getIncurredAmount(), this.getLoanType(), this.getAccountBalance());
    }

    /**
     * 转换为AccountTransInfoImportRuleConfigDo
     *
     * @param accountTransInfoParseRuleConfigFileBo 导入规则文件内容
     * @param createdBy                             创建人
     * @return 导入规则持久化对象
     */
    public static AccountTransInfoImportRuleConfigDo convertAccountTransInfoParseRuleConfigFileBo2This(AccountTransInfoParseRuleConfigFileBo accountTransInfoParseRuleConfigFileBo, String createdBy) {
        // 银行编码-银行名称
        String bankCodeName = accountTransInfoParseRuleConfigFileBo.getBankCodeName();
        // [银行编码，银行名称]
        String[] bankCodeNameArr = StringUtils.split(bankCodeName, "-");

        return AccountTransInfoImportRuleConfigDo.builder()
                .ruleId(UUID.randomUUID().toString())
                .bankCode(bankCodeNameArr[0])
                .bankName(bankCodeName)
                .ruleTypeEnum(AccountTransInfoImportRuleTypeEnum.BANK)
                .statusEnum(AccountTransInfoImportRuleStatusEnum.INIT)
                .createdBy(createdBy)
                .updatedBy(createdBy)
                .bankSerialNumberSort(accountTransInfoParseRuleConfigFileBo.getBankSerialNumberSort().contains("升序") ? BankSerialNumberSortEnum.ASC : BankSerialNumberSortEnum.DESC)
                .bankSerialNumber(AccountTransInfoImportRuleConfigDo.buildBankSerialNumberColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getBankSerialNumber())))
                .bankCardNo(AccountTransInfoImportRuleConfigDo.buildBankCardNoColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getBankCardNo())))
                .bankTransactionDate(AccountTransInfoImportRuleConfigDo.buildBankTransactionDateColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getBankTransactionDate())))
                .incurredAmount(AccountTransInfoImportRuleConfigDo.buildIncurredAmountColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getIncurredAmount())))
                .loanType(AccountTransInfoImportRuleConfigDo.buildLoanTypeColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getLoanType())))
                .accountBalance(AccountTransInfoImportRuleConfigDo.buildAccountBalanceColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getAccountBalance())))
                .purpose(AccountTransInfoImportRuleConfigDo.buildPurposeColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getPurpose())))
                .digest(AccountTransInfoImportRuleConfigDo.buildDigestColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getDigest())))
                .oppositeAccount(AccountTransInfoImportRuleConfigDo.buildOppositeAccountColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getOppositeAccount())))
                .oppositeName(AccountTransInfoImportRuleConfigDo.buildOppositeNameColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getOppositeName())))
                .oppositeOpeningBank(AccountTransInfoImportRuleConfigDo.buildOppositeOpeningBankColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getOppositeOpeningBank())))
                .valueDate(AccountTransInfoImportRuleConfigDo.buildValueDateColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getValueDate())))
                .transactionCode(AccountTransInfoImportRuleConfigDo.buildTransactionCodeColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getTransactionCode())))
                .currency(AccountTransInfoImportRuleConfigDo.buildCurrencyColumnsMapping(StringUtil.cleanCellContent(accountTransInfoParseRuleConfigFileBo.getCurrency())))
                .build();
    }

}
