package cn.caijiajia.payment.mgr.bo.account;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.TransInfoImportRuleLoanTypeConfig;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.ComparatorOperationEnum;
import cn.caijiajia.payment.common.enums.mgr.account.ConverRuleEnum;
import cn.caijiajia.payment.common.enums.mgr.account.TransInfoImportRuleTemplateEnum;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.StringUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountTransInfoFile2DoConvertRule {

    /**
     * <非标准表头, 标准模版>
     */
    private Map<String, TransInfoImportRuleTemplateEnum> fileHeadMapping;

    /**
     * <非标准表头, 数据列下标>
     */
    private Map<String, Integer> fileHeadIdxMapping;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 导入规则
     */
    private AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo;

    /**
     * 账户默认值相关配置
     */
    private PaymentConfigs paymentConfigs;

    /**
     * 表头行
     */
    private Integer headerRowNum;

    public AccountTransInfoDo parseFile2AccountTransInfoDo(Map<Integer, String> rowContentIdxContentMap) {
        AccountTransInfoDo accountTransInfoDo = new AccountTransInfoDo();

        TransInfoImportRuleTemplateEnum[] transInfoImportRuleTemplateEnumArray = TransInfoImportRuleTemplateEnum.values();
        for (int i = 0; i < transInfoImportRuleTemplateEnumArray.length; i++) {
            TransInfoImportRuleTemplateEnum transInfoImportRuleTemplateEnum = transInfoImportRuleTemplateEnumArray[i];
            switch (transInfoImportRuleTemplateEnum) {
                case BANK_CARD_NO:
                    // 银行账号
                    String accountNo = getAccountNo(rowContentIdxContentMap);
                    accountTransInfoDo.setAccountId(accountNo);
                    continue;
                case BANK_TRANSACTION_DATE:
                    // 银行交易日
                    Date bankTransactionDate = getBankTransactionDate(rowContentIdxContentMap);
                    accountTransInfoDo.setBankTransactionDate(bankTransactionDate);
                    continue;
                case BANK_SERIAL_NUMBER:
                    // *银行交易流水号
                    String bankSerialNumber = getBankSerialNumber(rowContentIdxContentMap);
                    accountTransInfoDo.setBankSerialNumber(bankSerialNumber);
                    accountTransInfoDo.setTransactionSerialNumber(bankSerialNumber);
                    continue;
                case INCURRED_AMOUNT:
                    // *发生额
                    Long incurredAmount = getIncurredAmount(rowContentIdxContentMap);
                    accountTransInfoDo.setIncurredAmount(incurredAmount);
                    continue;
                case LOAN_TYPE:
                    LoanTypeEnum loanTypeEnum = getLoanType(rowContentIdxContentMap);
                    accountTransInfoDo.setLoanType(loanTypeEnum);
                    continue;
                case ACCOUNT_BALANCE:
                    // 交易后余额
                    Long accountBalance = getAccountBalance(rowContentIdxContentMap);
                    accountTransInfoDo.setAccountBalance(accountBalance);
                    continue;
                case PURPOSE:
                    String purpose = getPurpose(rowContentIdxContentMap);
                    accountTransInfoDo.setPurpose(purpose);
                    continue;
                case DIGEST:
                    String digest = getDigest(rowContentIdxContentMap);
                    accountTransInfoDo.setDigest(digest);
                    continue;
                case OPPOSITE_ACCOUNT:
                    String oppositeAccount = getOppositeAccount(rowContentIdxContentMap);
                    accountTransInfoDo.setOppositeAccount(oppositeAccount);
                    continue;
                case OPPOSITE_NAME:
                    String oppositeName = getOppositeName(rowContentIdxContentMap);
                    accountTransInfoDo.setOppositeName(oppositeName);
                    continue;
                case OPPOSITE_OPENING_BANK:
                    String oppositeOpeningBank = getOppositeOpeningBank(rowContentIdxContentMap);
                    accountTransInfoDo.setOppositeOpeningBank(oppositeOpeningBank);
                    continue;
                case VALUE_DATE:
                    Date valueDate = getValueDate(rowContentIdxContentMap);
                    accountTransInfoDo.setValueDate(valueDate);
                    continue;
                case TRANSACTION_CODE:
                    String transactionCode = getTransactionCode(rowContentIdxContentMap);
                    accountTransInfoDo.setTransactionCode(transactionCode);
                    continue;
                case CURRENCY:
                    CurrencyEnum currencyEnum = getCurrencyEnum(rowContentIdxContentMap);
                    accountTransInfoDo.setCurrency(currencyEnum);
            }
        }
        return accountTransInfoDo;
    }

    /**
     * 账户信息
     *
     * @param rowContentIdxContentMap
     * @return
     */
    public String getAccountNo(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getBankCardNo();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        if (ConverRuleEnum.FILE_NAME.equals(defaultRuleEnum)) {
            // 文件名称为银行账号
            for (String supportFileSuffix : AccountTransInfoParseRuleConfigFileBo.SUPPORT_FILE_SUFFIX) {
                if (fileName.contains(supportFileSuffix)) {
                    fileName = fileName.replaceAll(supportFileSuffix, "");
                }
            }
            containsChineseCharThrowException(fileName);
            return fileName;
        }

        // 从数据文件中获取银行账号
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();
        String valueFormFile = getValueFormFile(ruleValue, rowContentIdxContentMap);
        if (StringUtils.isBlank(valueFormFile)) {
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), ruleValue);
        }
        containsChineseCharThrowException(valueFormFile);
        return valueFormFile;
    }

    /**
     * 内容包含中文字符，直接抛出异常
     *
     * @param str
     */
    private void containsChineseCharThrowException(String str) {
        if (!StringUtil.containsChineseChar(str)) {
            return;
        }

        throw new CjjServerException(ErrorRspCodeEnum.CONTENT_CONTAINS_CHINESE_CHAR_ERROR.getCode(), str);
    }

    /**
     * 账户余额
     *
     * @param rowContentIdxContentMap
     * @return
     */
    private Long getAccountBalance(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getAccountBalance();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();
        String accountBalanceStr = getValueFormFile(ruleValue, rowContentIdxContentMap);
        if (StringUtils.isBlank(accountBalanceStr)) {
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), ruleValue);
        }
        accountBalanceStr = StringUtils.replace(accountBalanceStr, ",", "");
        if (NumberUtils.isCreatable(accountBalanceStr)) {
            accountBalanceStr = accountBalanceStr.replace(",", "");
            return new BigDecimal(accountBalanceStr).multiply(new BigDecimal(100)).longValue();
        }
        throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), ruleValue);
    }

    /**
     * 银行交易日
     *
     * @param rowContentIdxContentMap
     * @return
     */
    public Date getBankTransactionDate(Map<Integer, String> rowContentIdxContentMap) {
        // 从数据文件中获取银行账号
        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getBankTransactionDate();
        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();

        String bankTransactionDateStr = getValueFormFile(ruleValue, rowContentIdxContentMap);
        Date bankTransactionDate = dateFormat(bankTransactionDateStr);
        if (bankTransactionDate == null) {
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), ruleValue);
        }
        return bankTransactionDate;
    }

    private String getBankSerialNumber(Map<Integer, String> rowContentIdxContentMap) {
        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getBankSerialNumber();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        if (ConverRuleEnum.RANDOM_INCREMENT.equals(defaultRuleEnum)) {
            return UUID.randomUUID().toString();
        }

        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();

        String bankSerialNumber = getValueFormFile(ruleValue, rowContentIdxContentMap);
        if (StringUtils.isBlank(bankSerialNumber)) {
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), ruleValue);
        }
        return bankSerialNumber;
    }

    /**
     * 根据对应银行名称的配置，使用对应的字段，如果是多个字段的情况下，取多个字段的加总后取绝对值
     * <p>
     * 注意：上传的银行流水文件可能是文本格式，需要识别为数字格式后再进行加总、取绝对值处理
     *
     * @param rowContentIdxContentMap
     * @return
     */
    private Long getIncurredAmount(Map<Integer, String> rowContentIdxContentMap) {
        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getIncurredAmount();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();

        String[] headConfigArr = ruleValue.contains("，") ? StringUtils.split(ruleValue, "，") : StringUtils.split(ruleValue, ",");

        BigDecimal amtSumBigDecimal = null;
        for (String headConfig : headConfigArr) {
            String valueStr = getValueFormFile(headConfig, rowContentIdxContentMap);
            if (StringUtils.isBlank(valueStr)) {
                continue;
            }
            // 去除千分位符号
            valueStr = StringUtils.replace(valueStr, ",", "");
            if (NumberUtils.isCreatable(valueStr)) {
                if (amtSumBigDecimal == null) {
                    amtSumBigDecimal = new BigDecimal(0);
                }

                BigDecimal amtBigDecimal = new BigDecimal(valueStr);
                amtSumBigDecimal = amtSumBigDecimal.add(amtBigDecimal.abs());
            }
        }

        if (amtSumBigDecimal == null) {
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), ruleValue);
        }

        return Math.abs(amtSumBigDecimal.multiply(new BigDecimal(100)).longValue());
    }

    /**
     * 借贷类型
     * <p>
     * 贷：贷；贷方；收入；流入；C；
     * 借：借；借方；支出；流出；D。
     * 按照这个模糊匹配哈
     *
     * @param rowContentIdxContentMap
     * @return
     */
    private LoanTypeEnum getLoanType(Map<Integer, String> rowContentIdxContentMap) {
        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getLoanType();
        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);

        if (ConverRuleEnum.CUSTOM.equals(defaultRuleEnum)) {
            // 自定义
            AccountTransInfoImportRuleConfigDo.LoanTypeRuleConfig loanRuleConfig = convertRuleConfig.getLoanRuleConfig();
            String loanFileHeadName = loanRuleConfig.getFileHeadName();
            if (StringUtils.isNotBlank(loanFileHeadName)) {
                String loanFileHeadValue = getValueFormFile(loanFileHeadName, rowContentIdxContentMap);
                if (StringUtils.isNotBlank(loanFileHeadValue)) {
                    String loanFileHeadValueStr = loanFileHeadValue.replace(",", "");
                    if (NumberUtils.isCreatable(loanFileHeadValueStr)) {
                        if (ComparatorOperationEnum.comparator(loanRuleConfig.getComparatorOperationEnum(), new BigDecimal(loanFileHeadValueStr), new BigDecimal(String.valueOf(loanRuleConfig.getThreshold())))) {
                            return LoanTypeEnum.LOAN;
                        }
                    }
                }
            }
            AccountTransInfoImportRuleConfigDo.LoanTypeRuleConfig borrowRuleConfig = convertRuleConfig.getBorrowRuleConfig();
            String borrowFileHeadName = borrowRuleConfig.getFileHeadName();
            if (StringUtils.isNotBlank(borrowFileHeadName)) {
                String loanFileHeadValue = getValueFormFile(borrowFileHeadName, rowContentIdxContentMap);
                if (StringUtils.isNotBlank(loanFileHeadValue)) {
                    String loanFileHeadValueStr = loanFileHeadValue.replace(",", "");
                    if (NumberUtils.isCreatable(loanFileHeadValueStr)) {
                        if (ComparatorOperationEnum.comparator(borrowRuleConfig.getComparatorOperationEnum(), new BigDecimal(loanFileHeadValueStr), new BigDecimal(String.valueOf(borrowRuleConfig.getThreshold())))) {
                            return LoanTypeEnum.BORROW;
                        }
                    }
                }
            }
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), "借贷类型");
        }

        // 从文件中读取
        String ruleValue = convertRuleConfig.getRuleValue();
        String contentStr = getValueFormFile(ruleValue, rowContentIdxContentMap);
        if (StringUtils.isBlank(contentStr)) {
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), ruleValue);
        }
        TransInfoImportRuleLoanTypeConfig transInfoImportRuleLoanTypeConfig = paymentConfigs.getTransInfoImportRuleLoanTypeConfig();
        Map<LoanTypeEnum, List<String>> loanTypeMap = transInfoImportRuleLoanTypeConfig.getLoanTypeMap();
        List<LoanTypeEnum> loanTypeEnumList = loanTypeMap.keySet().stream()
                .filter(loanTypeEnum -> {
                    List<String> loanTypeValueList = loanTypeMap.get(loanTypeEnum);
                    return loanTypeValueList.stream().anyMatch(loanTypeValue -> StringUtils.containsIgnoreCase(contentStr, loanTypeValue));
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(loanTypeEnumList)) {
            throw new CjjServerException(ErrorRspCodeEnum.ACCOUNT_TRANS_INFO_REQUIRED_PARAM_IS_NULL_ERROR.getCode(), "借贷类型");
        }
        return loanTypeEnumList.get(0);
    }

    private String getPurpose(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getPurpose();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();

        return getValueFormFile(ruleValue, rowContentIdxContentMap);
    }

    private String getDigest(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getDigest();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();

        return getValueFormFile(ruleValue, rowContentIdxContentMap);
    }

    private String getOppositeAccount(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getOppositeAccount();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();
        return getValueFormFile(ruleValue, rowContentIdxContentMap);
    }

    private String getOppositeName(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getOppositeName();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();
        return getValueFormFile(ruleValue, rowContentIdxContentMap);
    }

    private String getOppositeOpeningBank(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getOppositeOpeningBank();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();
        return getValueFormFile(ruleValue, rowContentIdxContentMap);
    }

    public CurrencyEnum getCurrencyEnum(Map<Integer, String> rowContentIdxContentMap) {
        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getCurrency();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();
        if (ConverRuleEnum.FIX_VALUE.equals(defaultRuleEnum)) {
            // 使用固定字段
            return CurrencyEnum.getCurrencyEnumByDesc(ruleValue);
        }

        // 从文件中读取
        String currencyEnumStr = getValueFormFile(ruleValue, rowContentIdxContentMap);
        return EnumUtils.getEnum(CurrencyEnum.class, currencyEnumStr);
    }

    private String getTransactionCode(Map<Integer, String> rowContentIdxContentMap) {

        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getTransactionCode();

        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();
        return getValueFormFile(ruleValue, rowContentIdxContentMap);
    }

    private Date getValueDate(Map<Integer, String> rowContentIdxContentMap) {
        // 从数据文件中获取银行账号
        AccountTransInfoImportRuleConfigDo.ColumnsMapping columnsMapping = accountTransInfoImportRuleConfigDo.getValueDate();
        ConverRuleEnum defaultRuleEnum = columnsMapping.getDefaultRuleEnum();
        AccountTransInfoImportRuleConfigDo.ConvertRuleConfig convertRuleConfig = columnsMapping.getConvertRuleConfigMap().get(defaultRuleEnum);
        String ruleValue = convertRuleConfig.getRuleValue();

        String valueDate = getValueFormFile(ruleValue, rowContentIdxContentMap);
        return dateFormat(valueDate);
    }

    /**
     * 数据文件中单独列
     *
     * @param columnName              数据文件中表头
     * @param rowContentIdxContentMap 行数据<key:列索引,value:列值>
     * @return 数据文件中列对应值
     */
    private String getValueFormFile(String columnName, Map<Integer, String> rowContentIdxContentMap) {
        Integer idx = this.fileHeadIdxMapping.get(StringUtil.cleanCellContent(columnName));
        if (!rowContentIdxContentMap.containsKey(idx)) {
            return null;
        }

        return StringUtil.cleanCellContent(rowContentIdxContentMap.get(idx));
    }

    /**
     * string 转成日期，支持以下格式的日期转换
     * <p>
     * 20240423
     * 2024-04-22 20:49:02
     * 2024-04-23
     * 2024/4/9
     *
     * @param dateStr
     * @return
     */
    private Date dateFormat(String dateStr) {
        if (StringUtils.isBlank(dateStr)) {
            return null;
        }

        String dateFormat = "yyyyMMdd";
        dateStr = StringUtils.replace(dateStr, "-", "");
        if (StringUtils.isBlank(dateStr)) {
            return null;
        }
        if (dateStr.contains("/")) {
            dateFormat = "yyyy/MM/dd";
        }
        if (dateStr.contains(":")) {
            dateFormat = dateFormat + " HH:mm:ss";
        }
        return DateUtil.stringToDate(dateStr, dateFormat);
    }
}
