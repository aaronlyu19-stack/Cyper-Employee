package cn.caijiajia.payment.mgr.service.account.parsefile.listener;

import cn.caijiajia.payment.common.bo.mgr.account.AccountTransInfoImportRuleConfigDo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.AccountTransFileSkipDataRowFlagConfig;
import cn.caijiajia.payment.common.enums.AccountTypeV2Enum;
import cn.caijiajia.payment.common.enums.mgr.account.AccountTransInfoImportDataSourceEnum;
import cn.caijiajia.payment.common.enums.mgr.account.BankSerialNumberSortEnum;
import cn.caijiajia.payment.domain.dto.account.AccountInfoDo;
import cn.caijiajia.payment.domain.dto.account.AccountTransInfoDo;
import cn.caijiajia.payment.mgr.bo.account.AccountTransInfoFile2DoConvertRule;
import cn.caijiajia.payment.repository.manager.master.IAccountInfoRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountTransInfoRepository;
import cn.caijiajia.payment.util.CollectionUtil;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.assertj.core.util.Lists;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 交易明细持久化
 */
@Slf4j
public class AccountTransInfoListener extends AnalysisEventListener<Map<Integer, String>> {

    private IAccountInfoRepository accountInfoRepository;

    private IAccountTransInfoRepository accountTransInfoRepository;

    /**
     * 账号信息
     */
    private Map<String, AccountInfoDo> accountInfoDoMap = Maps.newHashMap();

    /**
     * 银行账号对应交易明细
     */
    private List<AccountTransInfoDo> accountTransInfoDoList = Lists.newArrayList();

    private AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule;

    private PaymentConfigs paymentConfigs;

    public AccountTransInfoListener(IAccountTransInfoRepository accountTransInfoRepository, IAccountInfoRepository accountInfoRepository, AccountTransInfoFile2DoConvertRule accountTransInfoFile2DoConvertRule, PaymentConfigs paymentConfigs) {
        this.accountInfoRepository = accountInfoRepository;
        this.accountTransInfoRepository = accountTransInfoRepository;
        this.accountTransInfoFile2DoConvertRule = accountTransInfoFile2DoConvertRule;
        this.paymentConfigs = paymentConfigs;
    }

    /**
     * 读取每条数据会执行一次
     *
     * @param rowContentIdxContentMap    one row value. Is is same as {@link AnalysisContext#readRowHolder()}
     * @param analysisContext analysis context
     */
    @Override
    public void invoke(Map<Integer, String> rowContentIdxContentMap, AnalysisContext analysisContext) {
        log.debug("invoke 表头数据 excelHead={}", JSONObject.toJSONString(rowContentIdxContentMap));

        AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoFile2DoConvertRule.getAccountTransInfoImportRuleConfigDo();
        if (CollectionUtil.mapAllValueIsNull(rowContentIdxContentMap)
                || AccountTransFileSkipDataRowFlagConfig.skipDataRow(paymentConfigs.getAccountTransFileSkipDataRowFlagConfig(), accountTransInfoImportRuleConfigDo.getBankCode(), rowContentIdxContentMap.get(0))) {
            return;
        }

        // 账户交易信息
        AccountTransInfoDo accountTransInfoDo = accountTransInfoFile2DoConvertRule.parseFile2AccountTransInfoDo(rowContentIdxContentMap);
        accountTransInfoDo.setExt(AccountTransInfoImportDataSourceEnum.OFF_LINE.getCode());
        // 账户信息
        String accountNo = accountTransInfoDo.getAccountId();
        if (!accountInfoDoMap.containsKey(accountNo)) {
            // 账户信息不存在
            String bankCode = accountTransInfoImportRuleConfigDo.getBankCode();
            AccountInfoDo accountInfoDo = accountInfoRepository.getByUKAccountTypeNo(AccountTypeV2Enum.BANK, bankCode, accountNo);
            accountInfoDoMap.put(accountNo, accountInfoDo);
        }
        AccountInfoDo accountInfoDo = accountInfoDoMap.get(accountNo);
        accountTransInfoDo.setAccountId(accountInfoDo.getAccountId());

        accountTransInfoDoList.add(accountTransInfoDo);
    }

    /**
     * 所有数据读取完毕，会执行此方法
     *
     * @param analysisContext
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        if (CollectionUtils.isEmpty(accountTransInfoDoList)) {
            return;
        }

        AccountTransInfoImportRuleConfigDo accountTransInfoImportRuleConfigDo = accountTransInfoFile2DoConvertRule.getAccountTransInfoImportRuleConfigDo();
        BankSerialNumberSortEnum bankSerialNumberSort = accountTransInfoImportRuleConfigDo.getBankSerialNumberSort();
        if (BankSerialNumberSortEnum.DESC.equals(bankSerialNumberSort)) {
            long transInfoReverseStartTime = System.currentTimeMillis();
            Collections.reverse(accountTransInfoDoList);
            long transInfoReverseEndTime = System.currentTimeMillis();
            log.info("saveTransInfoByFile intervalTime save trans info detail reverse={}", transInfoReverseEndTime - transInfoReverseStartTime);
        }

        long transInfoSaveStartTime = System.currentTimeMillis();
        accountTransInfoRepository.insertBatchSelect(accountTransInfoDoList);
        long transInfoSaveEndTime = System.currentTimeMillis();
        log.info("saveTransInfoByFile intervalTime save trans info detail save={}", transInfoSaveEndTime - transInfoSaveStartTime);
    }

    @Override
    public void invokeHeadMap(Map headMap, AnalysisContext context) {
    }
}
