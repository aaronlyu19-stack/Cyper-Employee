package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleStatusEnum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportRuleTypeEnum;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import cn.caijiajia.payment.common.enums.mgr.account.TransInfoImportRuleTemplateEnum;
import cn.caijiajia.payment.repository.dto.AccountTransInfoImportRuleConfig;
import cn.caijiajia.payment.repository.dto.AccountTransInfoImportRuleConfigExample;
import cn.caijiajia.payment.repository.dto.converter.AccountTransInfoImportRuleConfigConverter;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoImportRuleConfigRepository;
import cn.caijiajia.payment.repository.master.AccountTransInfoImportRuleConfigMapper;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class AccountTransInfoImportRuleConfigRepositoryImpl implements IAccountTransInfoImportRuleConfigRepository {

    @Autowired
    private AccountTransInfoImportRuleConfigMapper accountTransInfoImportRuleConfigMapper;

    @Autowired
    private AccountTransInfoImportRuleConfigConverter accountTransInfoImportRuleConfigConverter;

    /**
     * 批量新增规则配置
     *
     * @param accountTransInfoImportRuleConfigDoList
     * @return
     */
    @Override
    public int batchInsert(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigDoList)) {
            return 0;
        }

        List<AccountTransInfoImportRuleConfig> accountTransInfoImportRuleConfigList = accountTransInfoImportRuleConfigDoList.stream()
                .map(accountTransInfoImportRuleConfigDo -> convert2AccountTransInfoImportRuleConfig(accountTransInfoImportRuleConfigDo))
                .collect(Collectors.toList());
        return accountTransInfoImportRuleConfigMapper.batchInsert(accountTransInfoImportRuleConfigList);
    }

    /**
     * 批量更新规则配置
     *
     * @param accountTransInfoImportRuleConfigDoList
     * @return
     */
    @Override
    public int batchUpdateByRuleTypeBankCodeKeySelective(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        boolean paramCheckFail = accountTransInfoImportRuleConfigDoList.stream()
                .anyMatch(accountTransInfoImportRuleConfigDo ->
                        StringUtils.isBlank(accountTransInfoImportRuleConfigDo.getRuleId()) || accountTransInfoImportRuleConfigDo.getRuleTypeEnum() == null);
        if (paramCheckFail) {
            // 强校验字段映射规则是否为null
            return 0;
        }

        // 构建完整的字段映射规则信息
        fullImportRuleConfigParam(accountTransInfoImportRuleConfigDoList);

        int countSum = 0;
        for (AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo : accountTransInfoImportRuleConfigDoList) {
            AccountTransInfoImportRuleConfig accountTransInfoImportRuleConfig = convert2AccountTransInfoImportRuleConfig(accountTransInfoImportRuleConfigDo);

            AccountTransInfoImportRuleConfigExample accountTransInfoImportRuleConfigExample = new AccountTransInfoImportRuleConfigExample();
            accountTransInfoImportRuleConfigExample.createCriteria()
                    .andRuleTypeEqualTo(accountTransInfoImportRuleConfigDo.getRuleTypeEnum().getCode())
                    .andRuleIdEqualTo(accountTransInfoImportRuleConfigDo.getRuleId());
            int count = accountTransInfoImportRuleConfigMapper.updateByExampleSelective(accountTransInfoImportRuleConfig, accountTransInfoImportRuleConfigExample);
            countSum += count;
        }

        if (countSum != accountTransInfoImportRuleConfigDoList.size()) {
            throw new CjjServerException(ErrorRspCodeEnum.DATA_BATCH_UPDATE_ERROR.getCode(), ErrorRspCodeEnum.DATA_BATCH_UPDATE_ERROR.getMsg());
        }
        return countSum;
    }

    @Override
    public int updateApprovingStatusByRuleTypeBankCodeKey(AccountTransInfoImportRuleTypeEnum ruleTypeEnum, List<String> bankCodeList, AccountTransInfoImportRuleStatusEnum accountTransInfoImportRuleStatusEnum) {
        Args.notEmpty(bankCodeList, "bankCodeList");
        Args.notNull(ruleTypeEnum, "ruleTypeEnum");

        AccountTransInfoImportRuleConfigExample example = new AccountTransInfoImportRuleConfigExample();
        example.createCriteria()
                .andRuleTypeEqualTo(ruleTypeEnum.getCode())
                .andBankCodeIn(bankCodeList);

        AccountTransInfoImportRuleConfig accountTransInfoImportRuleConfig = new AccountTransInfoImportRuleConfig();
        accountTransInfoImportRuleConfig.setExt2(accountTransInfoImportRuleStatusEnum.getCode());
        return accountTransInfoImportRuleConfigMapper.updateByExampleSelective(accountTransInfoImportRuleConfig, example);
    }

    @Override
    public AccountTransInfoImportRuleConfigDo getUkRuleTypeRuleId(AccountTransInfoImportRuleTypeEnum ruleType, String ruleId) {
        if (StringUtils.isBlank(ruleId) || ruleType == null) {
            return null;
        }

        AccountTransInfoImportRuleConfigExample accountTransInfoImportRuleConfigExample = new AccountTransInfoImportRuleConfigExample();
        accountTransInfoImportRuleConfigExample.createCriteria()
                .andRuleIdEqualTo(ruleId)
                .andRuleTypeEqualTo(ruleType.getCode());

        List<AccountTransInfoImportRuleConfig> accountTransInfoImportRuleConfigList = accountTransInfoImportRuleConfigMapper.selectByExample(accountTransInfoImportRuleConfigExample);

        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigList) || accountTransInfoImportRuleConfigList.size() > 1) {
            return null;
        }
        return convert2AccountTransInfoImportRuleConfigDo(accountTransInfoImportRuleConfigList.get(0));
    }

    /**
     * 查询导入规则详情
     *
     * @param ruleType   规则类型
     * @param bankCode   银行编码
     * @param statusEnum 状态
     * @return
     */
    @Override
    public AccountTransInfoImportRuleConfigDo getUkRuleTypeBankCode(AccountTransInfoImportRuleTypeEnum ruleType, String bankCode, AccountTransInfoImportRuleStatusEnum statusEnum) {
        if (ruleType == null || StringUtils.isBlank(bankCode)) {
            return null;
        }

        AccountTransInfoImportRuleConfigExample accountTransInfoImportRuleConfigExample = new AccountTransInfoImportRuleConfigExample();
        AccountTransInfoImportRuleConfigExample.Criteria criteria = accountTransInfoImportRuleConfigExample.createCriteria()
                .andRuleTypeEqualTo(ruleType.getCode())
                .andBankCodeEqualTo(bankCode);
        if (statusEnum != null) {
            criteria.andStatusEqualTo(statusEnum.getCode());
        }

        List<AccountTransInfoImportRuleConfig> accountTransInfoImportRuleConfigList = accountTransInfoImportRuleConfigMapper.selectByExample(accountTransInfoImportRuleConfigExample);

        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigList) || accountTransInfoImportRuleConfigList.size() > 1) {
            return null;
        }
        return convert2AccountTransInfoImportRuleConfigDo(accountTransInfoImportRuleConfigList.get(0));
    }

    /**
     * 分页查询规则配置
     *
     * @param ruleType     规则类型
     * @param bankCodeList 银行编码列表
     * @param ruleIdList   规则id列表 可选
     * @param statusEnum   状态
     * @param pageNum      当前页码
     * @param pageSize     每页大小
     * @return
     */
    @Override
    public PageInfo<AccountTransInfoImportRuleConfigDo> listByBankCodeOrRuleIdStatus(AccountTransInfoImportRuleTypeEnum ruleType, List<String> bankCodeList, List<String> ruleIdList, AccountTransInfoImportRuleStatusEnum statusEnum, Integer pageNum, Integer pageSize) {

        AccountTransInfoImportRuleConfigExample accountTransInfoImportRuleConfigExample = new AccountTransInfoImportRuleConfigExample();
        AccountTransInfoImportRuleConfigExample.Criteria criteria = accountTransInfoImportRuleConfigExample.createCriteria()
                .andRuleTypeEqualTo(ruleType.getCode());
        if (CollectionUtils.isNotEmpty(bankCodeList)) {
            criteria.andBankCodeIn(bankCodeList);
        }
        if (CollectionUtils.isNotEmpty(ruleIdList)) {
            criteria.andRuleIdIn(ruleIdList);
        }
        if (statusEnum != null) {
            if (AccountTransInfoImportRuleStatusEnum.approvalProcessStatus(statusEnum)) {
                // 审批流状态
                criteria.andExt2EqualTo(statusEnum.getCode());
            } else {
                criteria.andStatusEqualTo(statusEnum.getCode());
            }
        }
        accountTransInfoImportRuleConfigExample.setOrderByClause("id desc");

        Page<AccountTransInfoImportRuleConfig> accountTransInfoImportRuleConfigPage = PageHelper.startPage(pageNum, pageSize);
        accountTransInfoImportRuleConfigMapper.selectByExample(accountTransInfoImportRuleConfigExample);

        return convert2PageInfo(accountTransInfoImportRuleConfigPage);
    }

    /**
     * 查询所有账号信息
     *
     * @param ruleTypeEnum 规则类型
     * @return
     */
    @Override
    public List<AccountTransInfoImportRuleConfigDo> listAllBankInfo(AccountTransInfoImportRuleTypeEnum ruleTypeEnum, AccountTransInfoImportRuleStatusEnum statusEnum) {

        AccountTransInfoImportRuleConfigExample example = new AccountTransInfoImportRuleConfigExample();
        AccountTransInfoImportRuleConfigExample.Criteria criteria = example.createCriteria();
        if (ruleTypeEnum != null) {
            criteria.andRuleTypeEqualTo(ruleTypeEnum.getCode());
        }
        if (statusEnum != null) {
            criteria.andStatusEqualTo(statusEnum.getCode());
        }
        List<AccountTransInfoImportRuleConfig> accountTransInfoImportRuleConfigList = accountTransInfoImportRuleConfigMapper.selectByExample(example);

        if (CollectionUtils.isEmpty(accountTransInfoImportRuleConfigList)) {
            return null;
        }
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = accountTransInfoImportRuleConfigList.stream().map(item ->
                        AccountTransInfoImportRuleConfigDo.builder()
                                .bankCode(item.getBankCode())
                                .bankName(item.getBankName())
                                .build())
                .collect(Collectors.toList());
        return accountTransInfoImportRuleConfigDoList;
    }

    /**
     * 构建完整的映射规则信息
     *
     * @param accountTransInfoImportRuleConfigDoList
     */
    private void fullImportRuleConfigParam(List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList) {
        accountTransInfoImportRuleConfigDoList.forEach(accountTransInfoImportRuleConfigDo -> {
            if (accountTransInfoImportRuleConfigDo.anyNullColumnsMapping()) {
                AccountTransInfoImportRuleConfigDo ukRuleTypeBankCodeDB = getUkRuleTypeBankCode(accountTransInfoImportRuleConfigDo.getRuleTypeEnum(), accountTransInfoImportRuleConfigDo.getBankCode(), null);
                if (accountTransInfoImportRuleConfigDo.getBankSerialNumberSort() == null) {
                    accountTransInfoImportRuleConfigDo.setBankSerialNumberSort(ukRuleTypeBankCodeDB.getBankSerialNumberSort());
                }
                if (accountTransInfoImportRuleConfigDo.getBankSerialNumber() == null) {
                    accountTransInfoImportRuleConfigDo.setBankSerialNumber(ukRuleTypeBankCodeDB.getBankSerialNumber());
                }
                if (accountTransInfoImportRuleConfigDo.getBankCardNo() == null) {
                    accountTransInfoImportRuleConfigDo.setBankCardNo(ukRuleTypeBankCodeDB.getBankCardNo());
                }
                if (accountTransInfoImportRuleConfigDo.getBankTransactionDate() == null) {
                    accountTransInfoImportRuleConfigDo.setBankTransactionDate(ukRuleTypeBankCodeDB.getBankTransactionDate());
                }
                if (accountTransInfoImportRuleConfigDo.getIncurredAmount() == null) {
                    accountTransInfoImportRuleConfigDo.setIncurredAmount(ukRuleTypeBankCodeDB.getIncurredAmount());
                }
                if (accountTransInfoImportRuleConfigDo.getLoanType() == null) {
                    accountTransInfoImportRuleConfigDo.setLoanType(ukRuleTypeBankCodeDB.getLoanType());
                }
                if (accountTransInfoImportRuleConfigDo.getAccountBalance() == null) {
                    accountTransInfoImportRuleConfigDo.setAccountBalance(ukRuleTypeBankCodeDB.getAccountBalance());
                }

                if (accountTransInfoImportRuleConfigDo.getTransactionCode() == null) {
                    accountTransInfoImportRuleConfigDo.setTransactionCode(ukRuleTypeBankCodeDB.getTransactionCode());
                }
                if (accountTransInfoImportRuleConfigDo.getCurrency() == null) {
                    accountTransInfoImportRuleConfigDo.setCurrency(ukRuleTypeBankCodeDB.getCurrency());
                }
                if (accountTransInfoImportRuleConfigDo.getOppositeAccount() == null) {
                    accountTransInfoImportRuleConfigDo.setOppositeAccount(ukRuleTypeBankCodeDB.getOppositeAccount());
                }
                if (accountTransInfoImportRuleConfigDo.getOppositeName() == null) {
                    accountTransInfoImportRuleConfigDo.setOppositeName(ukRuleTypeBankCodeDB.getOppositeName());
                }
                if (accountTransInfoImportRuleConfigDo.getOppositeOpeningBank() == null) {
                    accountTransInfoImportRuleConfigDo.setOppositeOpeningBank(ukRuleTypeBankCodeDB.getOppositeOpeningBank());
                }
                if (accountTransInfoImportRuleConfigDo.getPurpose() == null) {
                    accountTransInfoImportRuleConfigDo.setPurpose(ukRuleTypeBankCodeDB.getPurpose());
                }
                if (accountTransInfoImportRuleConfigDo.getDigest() == null) {
                    accountTransInfoImportRuleConfigDo.setDigest(ukRuleTypeBankCodeDB.getDigest());
                }
                if (accountTransInfoImportRuleConfigDo.getValueDate() == null) {
                    accountTransInfoImportRuleConfigDo.setValueDate(ukRuleTypeBankCodeDB.getValueDate());
                }
            }
        });
    }

    /**
     * AccountTransInfoImportRuleConfig to AccountTransInfoImportRuleConfigDo
     *
     * @param accountTransInfoImportRuleConfigPage
     * @return
     */
    private PageInfo<AccountTransInfoImportRuleConfigDo> convert2PageInfo(Page<AccountTransInfoImportRuleConfig> accountTransInfoImportRuleConfigPage) {
        PageInfo<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoPageInfo = new PageInfo<>();
        // 数据信息
        List<AccountTransInfoImportRuleConfig> accountTransInfoImportRuleConfigList = accountTransInfoImportRuleConfigPage.getResult();
        List<AccountTransInfoImportRuleConfigDo> accountTransInfoImportRuleConfigDoList = Lists.newArrayList();
        if (!CollectionUtils.isEmpty(accountTransInfoImportRuleConfigList)) {
            accountTransInfoImportRuleConfigDoList = accountTransInfoImportRuleConfigList.stream()
                    .map(accountTransInfoImportRuleConfig -> convert2AccountTransInfoImportRuleConfigDo(accountTransInfoImportRuleConfig))
                    .collect(Collectors.toList());
        }
        accountTransInfoImportRuleConfigDoPageInfo.setList(accountTransInfoImportRuleConfigDoList);

        // 分页信息
        int pageNumResp = accountTransInfoImportRuleConfigPage.getPageNum();
        accountTransInfoImportRuleConfigDoPageInfo.setPageNum(pageNumResp);
        accountTransInfoImportRuleConfigDoPageInfo.setPageSize(accountTransInfoImportRuleConfigPage.getPageSize());
        // 总页数
        int pages = accountTransInfoImportRuleConfigPage.getPages();
        accountTransInfoImportRuleConfigDoPageInfo.setPages(pages);
        accountTransInfoImportRuleConfigDoPageInfo.setTotal(accountTransInfoImportRuleConfigPage.getTotal());
        accountTransInfoImportRuleConfigDoPageInfo.setHasNextPage(pageNumResp < pages);

        return accountTransInfoImportRuleConfigDoPageInfo;
    }

    /**
     * AccountTransInfoImportRuleConfig to AccountTransInfoImportRuleConfigDo
     *
     * @param accountTransInfoImportRuleConfig
     * @return
     */
    private AccountTransInfoImportRuleConfigDo convert2AccountTransInfoImportRuleConfigDo(AccountTransInfoImportRuleConfig accountTransInfoImportRuleConfig) {
        AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoImportRuleConfigConverter.mappingAccountTransInfoImportRuleConfig2AccountTransInfoImportRuleConfigDo(accountTransInfoImportRuleConfig);

        if (AccountTransInfoImportRuleStatusEnum.APPROVING.getCode().equals(accountTransInfoImportRuleConfig.getExt2())) {
            // 审批中状态
            accountTransInfoImportRuleConfigDo.setStatusEnum(AccountTransInfoImportRuleStatusEnum.APPROVING);
        } else {
            accountTransInfoImportRuleConfigDo.setStatusEnum(AccountTransInfoImportRuleStatusEnum.getByCode(accountTransInfoImportRuleConfig.getStatus()));
        }

        accountTransInfoImportRuleConfigDo.setRuleTypeEnum(AccountTransInfoImportRuleTypeEnum.getByCode(accountTransInfoImportRuleConfig.getRuleType()));

        String columnsMappingStr = accountTransInfoImportRuleConfig.getColumnsMapping();
        Map<String, JSONObject> columnsMapping = JSONObject.parseObject(columnsMappingStr, HashMap.class);
        // 银行名称读取规则
        accountTransInfoImportRuleConfigDo.setBankCardNo(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.BANK_CARD_NO));
        // 银行交易日读取规则
        accountTransInfoImportRuleConfigDo.setBankTransactionDate(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.BANK_TRANSACTION_DATE));
        // 银行流水读取规则
        accountTransInfoImportRuleConfigDo.setBankSerialNumber(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.BANK_SERIAL_NUMBER));
        // 银行流水排序规则
        accountTransInfoImportRuleConfigDo.setBankSerialNumberSort(EnumUtils.getEnumIgnoreCase(BankSerialNumberSortEnum.class, accountTransInfoImportRuleConfig.getExt1()));
        // 发生金额
        accountTransInfoImportRuleConfigDo.setIncurredAmount(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.INCURRED_AMOUNT));
        // 交易后余额
        accountTransInfoImportRuleConfigDo.setAccountBalance(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.ACCOUNT_BALANCE));
        // 借贷类型
        accountTransInfoImportRuleConfigDo.setLoanType(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.LOAN_TYPE));
        // 用途
        accountTransInfoImportRuleConfigDo.setPurpose(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.PURPOSE));
        // 摘要
        accountTransInfoImportRuleConfigDo.setDigest(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.DIGEST));
        // 对方账号
        accountTransInfoImportRuleConfigDo.setOppositeAccount(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.OPPOSITE_ACCOUNT));
        // 对方名称
        accountTransInfoImportRuleConfigDo.setOppositeName(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.OPPOSITE_NAME));
        // 对方户行
        accountTransInfoImportRuleConfigDo.setOppositeOpeningBank(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.OPPOSITE_OPENING_BANK));
        // 起息日
        accountTransInfoImportRuleConfigDo.setValueDate(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.VALUE_DATE));
        // 交易代码
        accountTransInfoImportRuleConfigDo.setTransactionCode(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.TRANSACTION_CODE));
        // 币种
        accountTransInfoImportRuleConfigDo.setCurrency(convertStr2ColumnsMapping(columnsMapping, TransInfoImportRuleTemplateEnum.CURRENCY));

        return accountTransInfoImportRuleConfigDo;
    }

    private AccountTransInfoImportRuleConfigDo.ColumnsMapping convertStr2ColumnsMapping(Map<String, JSONObject> columnsMapping, TransInfoImportRuleTemplateEnum transInfoImportRuleTemplateEnum) {
        if (!columnsMapping.containsKey(transInfoImportRuleTemplateEnum.name())) {
            return null;
        }

        return JSONObject.parseObject(columnsMapping.get(transInfoImportRuleTemplateEnum.name()).toString(), AccountTransInfoImportRuleConfigDo.ColumnsMapping.class);
    }

    /**
     * AccountTransInfoImportRuleConfigDo to AccountTransInfoImportRuleConfig
     *
     * @param accountTransInfoImportRuleConfigDo
     * @return
     */
    private AccountTransInfoImportRuleConfig convert2AccountTransInfoImportRuleConfig(AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo) {
        AccountTransInfoImportRuleConfig accountTransInfoImportRuleConfig = accountTransInfoImportRuleConfigConverter.mappingAccountTransInfoImportRuleConfigDo2AccountTransInfoImportRuleConfig(accountTransInfoImportRuleConfigDo);

        accountTransInfoImportRuleConfig.setRuleType(accountTransInfoImportRuleConfigDo.getRuleTypeEnum().getCode());
        accountTransInfoImportRuleConfig.setStatus(accountTransInfoImportRuleConfigDo.getStatusEnum().getCode());
        // 银行流水排序规则
        accountTransInfoImportRuleConfig.setExt1(accountTransInfoImportRuleConfigDo.getBankSerialNumberSort().name());

        if (!StringUtils.isBlank(accountTransInfoImportRuleConfigDo.getExt2())) {
            accountTransInfoImportRuleConfig.setExt2(accountTransInfoImportRuleConfigDo.getExt2());
        }

        Map<TransInfoImportRuleTemplateEnum, AccountTransInfoImportRuleConfigDo.ColumnsMapping> columnsMapping = Maps.newHashMap();
        // 银行名称读取规则
        columnsMapping.put(TransInfoImportRuleTemplateEnum.BANK_CARD_NO, accountTransInfoImportRuleConfigDo.getBankCardNo());
        // 银行交易日读取规则
        columnsMapping.put(TransInfoImportRuleTemplateEnum.BANK_TRANSACTION_DATE, accountTransInfoImportRuleConfigDo.getBankTransactionDate());
        // 银行流水读取规则
        columnsMapping.put(TransInfoImportRuleTemplateEnum.BANK_SERIAL_NUMBER, accountTransInfoImportRuleConfigDo.getBankSerialNumber());
        // 发生金额
        columnsMapping.put(TransInfoImportRuleTemplateEnum.INCURRED_AMOUNT, accountTransInfoImportRuleConfigDo.getIncurredAmount());
        // 交易后余额
        columnsMapping.put(TransInfoImportRuleTemplateEnum.ACCOUNT_BALANCE, accountTransInfoImportRuleConfigDo.getAccountBalance());
        // 借贷类型
        columnsMapping.put(TransInfoImportRuleTemplateEnum.LOAN_TYPE, accountTransInfoImportRuleConfigDo.getLoanType());
        // 用途
        columnsMapping.put(TransInfoImportRuleTemplateEnum.PURPOSE, accountTransInfoImportRuleConfigDo.getPurpose());
        // 摘要
        columnsMapping.put(TransInfoImportRuleTemplateEnum.DIGEST, accountTransInfoImportRuleConfigDo.getDigest());
        // 对方账号
        columnsMapping.put(TransInfoImportRuleTemplateEnum.OPPOSITE_ACCOUNT, accountTransInfoImportRuleConfigDo.getOppositeAccount());
        // 对方名称
        columnsMapping.put(TransInfoImportRuleTemplateEnum.OPPOSITE_NAME, accountTransInfoImportRuleConfigDo.getOppositeName());
        // 对方户行
        columnsMapping.put(TransInfoImportRuleTemplateEnum.OPPOSITE_OPENING_BANK, accountTransInfoImportRuleConfigDo.getOppositeOpeningBank());
        // 起息日
        columnsMapping.put(TransInfoImportRuleTemplateEnum.VALUE_DATE, accountTransInfoImportRuleConfigDo.getValueDate());
        // 交易代码
        columnsMapping.put(TransInfoImportRuleTemplateEnum.TRANSACTION_CODE, accountTransInfoImportRuleConfigDo.getTransactionCode());
        // 币种
        columnsMapping.put(TransInfoImportRuleTemplateEnum.CURRENCY, accountTransInfoImportRuleConfigDo.getCurrency());

        accountTransInfoImportRuleConfig.setColumnsMapping(JSONObject.toJSONString(columnsMapping));

        accountTransInfoImportRuleConfig.setVersion(1);
        return accountTransInfoImportRuleConfig;
    }
}
