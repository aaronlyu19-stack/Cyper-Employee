package cn.caijiajia.payment.common.bo.mgr.account;

import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import cn.caijiajia.payment.common.enums.mgr.account.ComparatorOperationEnum;
import cn.caijiajia.payment.common.enums.mgr.account.ConverRuleEnum;
import cn.caijiajia.payment.common.enums.mgr.account.TransInfoImportRuleTemplateEnum;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;
import java.util.Map;
import java.util.Objects;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransInfoImportRuleConfigDo {

    private Long id;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private String ruleId;

    /**
     * 规则类型
     */
    private AccountTransInfoImportRuleTypeEnum ruleTypeEnum;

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
    private AccountTransInfoImportRuleStatusEnum statusEnum;

    /**
     * 规则创建人
     */
    @ApiModelProperty(value = "规则创建人")
    private String createdBy;

    /**
     * 规则更新人
     */
    @ApiModelProperty(value = "规则更新人")
    private String updatedBy;

    /**
     * 规则创建时间
     */
    @ApiModelProperty(value = "规则创建时间")
    private Date createdAt;

    /**
     * 规则更新时间
     */
    @ApiModelProperty(value = "规则更新时间")
    private Date updatedAt;

    /**
     * 审批状态
     */
    private String ext2;

    /**
     * 银行流水号排序规则,DESC-降序，ASC-升序
     */
    @ApiModelProperty(value = "银行流水号排序规则,DESC-降序，ASC-升序")
    private BankSerialNumberSortEnum bankSerialNumberSort;

    @ApiModelProperty(value = "银行流水号")
    private ColumnsMapping bankSerialNumber;

    @ApiModelProperty(value = "银行账号")
    private ColumnsMapping bankCardNo;

    /**
     * 银行交易时间
     */
    @ApiModelProperty(value = "银行交易时间")
    private ColumnsMapping bankTransactionDate;

    /**
     * 发生金额
     */
    @ApiModelProperty(value = "发生金额")
    private ColumnsMapping incurredAmount;

    /**
     * 借贷类型
     */
    @ApiModelProperty(value = "借贷类型")
    private ColumnsMapping loanType;

    /**
     * 余额
     */
    @ApiModelProperty(value = "余额")
    private ColumnsMapping accountBalance;

    /**
     * 用途
     */
    @ApiModelProperty(value = "用途")
    private ColumnsMapping purpose;

    /**
     * 摘要
     */
    @ApiModelProperty(value = "摘要")
    private ColumnsMapping digest;

    /**
     * 对方账号
     */
    @ApiModelProperty(value = "对方账号")
    private ColumnsMapping oppositeAccount;

    /**
     * 对方名称
     */
    @ApiModelProperty(value = "对方名称")
    private ColumnsMapping oppositeName;

    /**
     * 对方户行
     */
    @ApiModelProperty(value = "对方户行")
    private ColumnsMapping oppositeOpeningBank;

    /**
     * 起息日
     */
    @ApiModelProperty(value = "起息日")
    private ColumnsMapping valueDate;

    /**
     * 交易代码
     */
    @ApiModelProperty(value = "交易代码")
    private ColumnsMapping transactionCode;

    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private ColumnsMapping currency;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ColumnsMapping {
        /**
         * 文件中表头名称
         */
        private String sourceHeaderName;

        private boolean isRequired;

        /**
         * 默认转换规则
         */
        private ConverRuleEnum defaultRuleEnum;

        /**
         * 转换规则配置
         * key：转换规则枚举，读取已存在的值，文件名称，随机自增，自定义
         */
        private Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap;

    }

    /**
     * 转换规则配置
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ConvertRuleConfig {

        /**
         * 转换规则默认值
         */
        private String ruleValue;

        /**
         * 贷规则
         */
        private LoanTypeRuleConfig loanRuleConfig;

        /**
         * 借规则
         */
        private LoanTypeRuleConfig borrowRuleConfig;

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class LoanTypeRuleConfig {
        /**
         * 对应列名
         */
        private String fileHeadName;

        /**
         * 运算符
         */
        private ComparatorOperationEnum comparatorOperationEnum;

        /**
         * 阈值
         */
        private Integer threshold;
    }

    public static String getColumnsMappingDesc(ColumnsMapping columnsMapping) {
        if (columnsMapping == null) {
            return null;
        }
        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        switch (defaultRuleEnum) {
            case CUSTOM:
                LoanTypeRuleConfig loanRuleConfig = convertRuleConfig.getLoanRuleConfig();
                StringBuilder customDescSB = new StringBuilder();
                if (!Objects.isNull(loanRuleConfig)) {
                    customDescSB.append(String.format("贷：%s %s %s;", loanRuleConfig.getFileHeadName(), loanRuleConfig.getComparatorOperationEnum().getCode(), loanRuleConfig.getThreshold()));
                }
                LoanTypeRuleConfig borrowRuleConfig = convertRuleConfig.getBorrowRuleConfig();
                if (!Objects.isNull(borrowRuleConfig)) {
                    customDescSB.append(String.format(" 借：%s %s %s", borrowRuleConfig.getFileHeadName(), borrowRuleConfig.getComparatorOperationEnum().getCode(), borrowRuleConfig.getThreshold()));
                }
                return customDescSB.toString();
            case FIX_VALUE:
            case FILE_FIELD:
                return convertRuleConfig.getRuleValue();
            default:
                return defaultRuleEnum.getDesc();
        }
    }

    public boolean anyNullColumnsMapping() {
        return null == this.getBankSerialNumberSort() ||
                null == this.getBankSerialNumber() ||
                null == this.getBankCardNo() ||
                null == this.getBankTransactionDate() ||
                null == this.getIncurredAmount() ||
                null == this.getLoanType() ||
                null == this.getAccountBalance() ||
                null == this.getPurpose() ||
                null == this.getDigest() ||
                null == this.getOppositeAccount() ||
                null == this.getOppositeName() ||
                null == this.getOppositeOpeningBank() ||
                null == this.getValueDate() ||
                null == this.getTransactionCode() ||
                null == this.getCurrency();
    }

    /**
     * 银行账号解析规则
     * 解析规则：1.读取文件模版中字段；2.读取文件名称
     * 优先使用 1，若 1不存在使用 2
     *
     * @param bankCardNo
     * @return
     */
    public static ColumnsMapping buildBankCardNoColumnsMapping(String bankCardNo) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(StringUtils.isBlank(bankCardNo) ? "" : bankCardNo).build());
        convertRuleConfigMap.put(ConverRuleEnum.FILE_NAME, ConvertRuleConfig.builder().ruleValue(ConverRuleEnum.FILE_NAME.getDesc()).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .isRequired(Boolean.TRUE)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.BANK_CARD_NO.getTemplateFieldName())
                .build();
    }

    /**
     * 银行交易日解析规则
     * 解析规则：1.读取文件模版中字段
     *
     * @param bankTransactionDate
     * @return
     */
    public static ColumnsMapping buildBankTransactionDateColumnsMapping(String bankTransactionDate) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(bankTransactionDate).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .isRequired(Boolean.TRUE)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.BANK_TRANSACTION_DATE.getTemplateFieldName())
                .build();
    }

    /**
     * 银行流水解析规则
     * 解析规则：1.读取文件模版中字段；2.随机自增
     * 优先使用 1，若 1不存在使用 2
     *
     * @param bankSerialNumber
     * @return
     */
    public static ColumnsMapping buildBankSerialNumberColumnsMapping(String bankSerialNumber) {

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(StringUtils.isBlank(bankSerialNumber) ? "" : bankSerialNumber).build());
        convertRuleConfigMap.put(ConverRuleEnum.RANDOM_INCREMENT, ConvertRuleConfig.builder().ruleValue(ConverRuleEnum.RANDOM_INCREMENT.getDesc()).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .isRequired(Boolean.TRUE)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.BANK_SERIAL_NUMBER.getTemplateFieldName())
                .build();
    }

    /**
     * 发生额
     * 解析规则：1.读取文件模版中字段
     *
     * @param incurredAmount
     * @return
     */
    public static ColumnsMapping buildIncurredAmountColumnsMapping(String incurredAmount) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(incurredAmount).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .isRequired(Boolean.TRUE)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.INCURRED_AMOUNT.getTemplateFieldName())
                .build();
    }

    /**
     * 交易后余额
     * 解析规则：1.读取文件模版中字段
     *
     * @param accountBalance
     * @return
     */
    public static ColumnsMapping buildAccountBalanceColumnsMapping(String accountBalance) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(accountBalance).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .isRequired(Boolean.TRUE)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.ACCOUNT_BALANCE.getTemplateFieldName())
                .build();
    }

    /**
     * 借贷类型
     * <p>
     * 解析规则：1.读取文件模版中字段；2.自定义
     * 优先使用 1，若 1不存在使用 2
     *
     * @param loanType
     * @return
     */
    public static ColumnsMapping buildLoanTypeColumnsMapping(String loanType) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(loanType).build());
        convertRuleConfigMap.put(ConverRuleEnum.CUSTOM, ConvertRuleConfig.builder().ruleValue(loanType).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .isRequired(Boolean.TRUE)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.LOAN_TYPE.getTemplateFieldName())
                .build();
    }

    /**
     * 用途
     * 解析规则：1.读取文件模版中字段
     *
     * @param purpose
     * @return
     */
    public static ColumnsMapping buildPurposeColumnsMapping(String purpose) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(purpose).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.PURPOSE.getTemplateFieldName())
                .build();
    }

    /**
     * 摘要
     * 解析规则：1.读取文件模版中字段
     *
     * @param digest
     * @return
     */
    public static ColumnsMapping buildDigestColumnsMapping(String digest) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(digest).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.DIGEST.getTemplateFieldName())
                .build();
    }

    /**
     * 对方账号
     * 解析规则：1.读取文件模版中字段
     *
     * @param oppositeAccount
     * @return
     */
    public static ColumnsMapping buildOppositeAccountColumnsMapping(String oppositeAccount) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(oppositeAccount).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.OPPOSITE_ACCOUNT.getTemplateFieldName())
                .build();
    }

    /**
     * 对方户名
     * 解析规则：1.读取文件模版中字段
     *
     * @param oppositeName
     * @return
     */
    public static ColumnsMapping buildOppositeNameColumnsMapping(String oppositeName) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(oppositeName).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.OPPOSITE_NAME.getTemplateFieldName())
                .build();
    }

    public static ColumnsMapping buildOppositeOpeningBankColumnsMapping(String oppositeOpeningBank) {

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(oppositeOpeningBank).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.OPPOSITE_OPENING_BANK.getTemplateFieldName())
                .build();
    }

    public static ColumnsMapping buildValueDateColumnsMapping(String valueDate) {

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(valueDate).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.VALUE_DATE.getTemplateFieldName())
                .build();
    }

    public static ColumnsMapping buildTransactionCodeColumnsMapping(String transactionCode) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(transactionCode).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.TRANSACTION_CODE.getTemplateFieldName())
                .build();
    }

    public static ColumnsMapping buildCurrencyColumnsMapping(String currency) {
        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(StringUtils.isBlank(currency) ? "" : currency).build());
        convertRuleConfigMap.put(ConverRuleEnum.FIX_VALUE, ConvertRuleConfig.builder().ruleValue(StringUtils.isBlank(currency) ? "" : currency).build());

        return ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .sourceHeaderName(TransInfoImportRuleTemplateEnum.CURRENCY.getTemplateFieldName())
                .build();
    }
}
