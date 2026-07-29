package cn.caijiajia.payment.mgr.service.account.parsefile.listener;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountTransFileSkipDataRowFlagConfig;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.AccountStatusEnum;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.mgr.bo.account.AccountTransInfoFile2DoConvertRule;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * 保存账户信息
 */
@Slf4j
public class AccountInfoListener extends AnalysisEventListener<Map<Integer, String>> {

    private IAccountInfoRepository accountInfoRepository;

    private SequenceClient sequenceClient;

    /**
     * 账号信息
     */
    private Map<String, AccountInfoDo> accountInfoDoMap = Maps.newHashMap();

    /**
     * 待新增账户信息
     */
    private List<AccountInfoDo> insertAccountInfoDoList = Lists.newArrayList();

    private AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule;

    /**
     * 所有银行账号id及交易日信息：银行账号id-交易日
     */
    private Map<String, Set<String>> accountIdTransDateListMap;

    private PaymentConfigs paymentConfigs;

    public AccountInfoListener(IAccountInfoRepository accountInfoRepository, SequenceClient sequenceClient, AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule, Map<String, Set<String>> accountIdTransDateListMap, PaymentConfigs paymentConfigs) {
        this.accountInfoRepository = accountInfoRepository;
        this.sequenceClient = sequenceClient;
        this.accountTransInfoFile2DoConvertRule = accountTransInfoFile2DoConvertRule;
        this.accountIdTransDateListMap = accountIdTransDateListMap;
        this.paymentConfigs = paymentConfigs;
    }

    /**
     * 读取每条数据会执行一次
     *
     * @param rowContentIdxContentMap one row value. Is same as {@link AnalysisContext#readRowHolder()}
     * @param analysisContext         analysis context
     */
    @Override
    public void invoke(Map<Integer, String> rowContentIdxContentMap, AnalysisContext analysisContext) {
        // 银行账号
        AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoFile2DoConvertRule.getAccountTransInfoImportRuleConfigDo();
        String accountNo = accountTransInfoFile2DoConvertRule.getAccountNo(rowContentIdxContentMap);
        if (CollectionUtil.mapAllValueIsNull(rowContentIdxContentMap)
                || AccountTransFileSkipDataRowFlagConfig.skipDataRow(paymentConfigs.getAccountTransFileSkipDataRowFlagConfig(), accountTransInfoImportRuleConfigDo.getBankCode(), rowContentIdxContentMap.get(0))) {
            return;
        }

        if (accountInfoDoMap.containsKey(accountNo)) {
            // 账户信息已存在
            AccountInfoDo accountInfoDo = accountInfoDoMap.get(accountNo);
            buildAccountIdTransDateListMap(accountInfoDo, rowContentIdxContentMap);
            return;
        }

        AccountInfoDo accountInfoDo = accountInfoRepository.getByUKAccountTypeNo(AccountTypeV2Enum.BANK, accountTransInfoImportRuleConfigDo.getBankCode(), accountNo);
        if (accountInfoDo == null) {
            // 表中不存在账户信息
            accountInfoDo = new AccountInfoDo();
            String accountId = createAccountId(AccountTypeV2Enum.BANK);
            accountInfoDo.setAccountId(accountId);
            accountInfoDo.setAccountNo(accountNo);
            accountInfoDo.setAccountType(AccountTypeV2Enum.BANK);
            accountInfoDo.setBankType(accountTransInfoImportRuleConfigDo.getBankCode());
            accountInfoDo.setBankTypeName(accountTransInfoImportRuleConfigDo.getBankName());
            accountInfoDo.setAccountStatus(AccountStatusEnum.NORMAL.getCode());
            accountInfoDo.setCurrency(accountTransInfoFile2DoConvertRule.getCurrencyEnum(rowContentIdxContentMap));
            insertAccountInfoDoList.add(accountInfoDo);
        }
        accountInfoDoMap.put(accountNo, accountInfoDo);

        buildAccountIdTransDateListMap(accountInfoDo, rowContentIdxContentMap);
    }

    private void buildAccountIdTransDateListMap(AccountInfoDo accountInfoDo, Map<Integer, String> rowContentIdxContentMap) {
        Date bankTransactionDate = accountTransInfoFile2DoConvertRule.getBankTransactionDate(rowContentIdxContentMap);
        String dateYMD = DateUtil.dateToString(bankTransactionDate, DateUtil.DATA_FORMAT_YMD);
        if(accountIdTransDateListMap.containsKey(accountInfoDo.getAccountId())){
            accountIdTransDateListMap.get(accountInfoDo.getAccountId()).add(dateYMD);
        } else {
            accountIdTransDateListMap.put(accountInfoDo.getAccountId(), Sets.newHashSet(dateYMD));
        }
    }

    /**
     * 所有数据读取完毕，会执行此方法
     *
     * @param analysisContext
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        if (CollectionUtils.isEmpty(insertAccountInfoDoList)) {
            return;
        }

        insertAccountInfoDoList.forEach(accountInfoDo -> accountInfoRepository.insertSelective(accountInfoDo));
    }

    @Override
    public void invokeHeadMap(Map headMap, AnalysisContext context) {
    }

    private String createAccountId(AccountTypeV2Enum accountTypeEnum) {
        String accountIdPre = accountTypeEnum.getAccountIdPre();
        String seqStr = String.valueOf(sequenceClient.getNormalSeqNum(PaymentConstants.ACCOUNT_INFO_ACCOUNT_ID_SERIAL_SEQ_KEY));
        return accountIdPre + "_" + seqStr;
    }

}
