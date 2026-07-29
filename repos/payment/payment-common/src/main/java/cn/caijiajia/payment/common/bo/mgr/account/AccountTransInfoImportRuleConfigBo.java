package cn.caijiajia.payment.common.bo.mgr.account;

import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.ConverRuleEnum;
import cn.caijiajia.payment.common.enums.mgr.account.TransInfoImportRuleTemplateEnum;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * 交易明细导入规则配置
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AccountTransInfoImportRuleConfigBo {
    /**
     * 主键
     */
    private Long id;

    /**
     * 规则id
     */
    private String ruleId;

    /**
     * 规则类型
     */
    private AccountTransInfoImportRuleTypeEnum ruleType;

    /**
     * 银行编码
     */
    private String bankCode;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 列解析映射
     * key: 目标列
     * value: 来源列信息
     * <p>
     * demo
     * {
     * "bankCodeName":{
     * "defaultRule": "读取已经存在字段",
     * "convertRuleConfigMap":{
     * "读取已经存在字段":{"value":"CMBC-银行名称"},
     * "文件名称":{}
     * }
     * },
     * "bankSerialNumberSort":{
     * "defaultRule": "读取已经存在字段",
     * "convertRuleConfigMap":{
     * "读取已经存在字段":{"ruleValue":"CMBC-银行名称"},
     * "文件名称":{},
     * "随机自增":{},
     * "自定义":{}
     * }
     * }
     * }
     */
    private Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping;

    /**
     * 状态
     */
    private AccountTransInfoImportRuleStatusEnum status;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 更新人
     */
    private String updatedBy;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ColumnsMapping {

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

    }

    // todo-gzz: 待重构，工厂模式

    /**
     * 银行账号解析规则
     * 解析规则：1.读取文件模版中字段；2.读取文件名称
     * 优先使用 1，若 1不存在使用 2
     *
     * @param bankCardNo
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildBankCardNoColumnsMapping(String bankCardNo) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(bankCardNo).build());
        convertRuleConfigMap.put(ConverRuleEnum.FILE_NAME, ConvertRuleConfig.builder().ruleValue(bankCardNo).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.BANK_CARD_NO, ColumnsMapping.builder()
                .defaultRuleEnum(StringUtils.isBlank(bankCardNo) ? ConverRuleEnum.FILE_NAME : ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 银行交易日解析规则
     * 解析规则：1.读取文件模版中字段
     *
     * @param bankTransactionDate
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildBankTransactionDateColumnsMapping(String bankTransactionDate) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(bankTransactionDate).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.BANK_TRANSACTION_DATE, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 银行流水解析规则
     * 解析规则：1.读取文件模版中字段；2.随机自增
     * 优先使用 1，若 1不存在使用 2
     *
     * @param bankSerialNumber
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildBankSerialNumberColumnsMapping(String bankSerialNumber) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(bankSerialNumber).build());
        convertRuleConfigMap.put(ConverRuleEnum.RANDOM_INCREMENT, ConvertRuleConfig.builder().ruleValue(bankSerialNumber).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.BANK_SERIAL_NUMBER, ColumnsMapping.builder()
                .defaultRuleEnum(StringUtils.isBlank(bankSerialNumber) ? ConverRuleEnum.RANDOM_INCREMENT : ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 发送额
     * 解析规则：1.读取文件模版中字段
     *
     * @param incurredAmount
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildIncurredAmountColumnsMapping(String incurredAmount) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(incurredAmount).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.INCURRED_AMOUNT, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 交易后余额
     * 解析规则：1.读取文件模版中字段
     *
     * @param accountBalance
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildAccountBalanceColumnsMapping(String accountBalance) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(accountBalance).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.ACCOUNT_BALANCE, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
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
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildLoanTypeColumnsMapping(String loanType) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(loanType).build());
        convertRuleConfigMap.put(ConverRuleEnum.CUSTOM, ConvertRuleConfig.builder().ruleValue(loanType).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.LOAN_TYPE, ColumnsMapping.builder()
                .defaultRuleEnum(StringUtils.isBlank(loanType) ? ConverRuleEnum.CUSTOM : ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 用途
     * 解析规则：1.读取文件模版中字段
     *
     * @param purpose
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildPurposeColumnsMapping(String purpose) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(purpose).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.PURPOSE, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 摘要
     * 解析规则：1.读取文件模版中字段
     *
     * @param digest
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildDigestColumnsMapping(String digest) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(digest).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.DIGEST, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 对方账号
     * 解析规则：1.读取文件模版中字段
     *
     * @param oppositeAccount
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildOppositeAccountColumnsMapping(String oppositeAccount) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(oppositeAccount).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.OPPOSITE_ACCOUNT, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    /**
     * 对方户名
     * 解析规则：1.读取文件模版中字段
     *
     * @param oppositeName
     * @return
     */
    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildOppositeNameColumnsMapping(String oppositeName) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(oppositeName).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.OPPOSITE_NAME, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildOppositeOpeningBankColumnsMapping(String oppositeOpeningBank) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(oppositeOpeningBank).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.OPPOSITE_OPENING_BANK, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildValueDateColumnsMapping(String valueDate) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(valueDate).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.VALUE_DATE, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildTransactionCodeColumnsMapping(String transactionCode) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(transactionCode).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.TRANSACTION_CODE, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }

    public static Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> buildCurrencyColumnsMapping(String currency) {
        Map<TransInfoImportRuleTemplateEnum, ColumnsMapping> columnsMapping = Maps.newHashMap();

        // 转换规则选项
        Map<ConverRuleEnum, ConvertRuleConfig> convertRuleConfigMap = Maps.newHashMap();
        convertRuleConfigMap.put(ConverRuleEnum.FILE_FIELD, ConvertRuleConfig.builder().ruleValue(currency).build());
        convertRuleConfigMap.put(ConverRuleEnum.FIX_VALUE, ConvertRuleConfig.builder().ruleValue(currency).build());
        columnsMapping.put(TransInfoImportRuleTemplateEnum.CURRENCY, ColumnsMapping.builder()
                .defaultRuleEnum(ConverRuleEnum.FILE_FIELD)
                .convertRuleConfigMap(convertRuleConfigMap)
                .build());

        return columnsMapping;
    }
}
