package cn.caijiajia.fundcore.job.credit;

import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.job.credit.bo.RefreshCreditLimitContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.CreditInfoService;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.DefaultCreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.credit.availablelimit.ICreditLimitService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;

/**
 * 轻重资产额度刷新统一逻辑处理job
 * <p>
 * Created by huangshimin on 2024/2/2.
 */
@JobInfo
public class RefreshCreditLimitJob extends JobExecutor {

    @Autowired
    @Lazy
    private List<ICreditLimitService> creditAvailableLimitServices;

    @Autowired
    @Lazy
    private DefaultCreditLimitService defaultCreditAvailableLimitService;

    @Autowired
    private CreditInfoService creditInfoService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;

    @Override
    public JobResult execute(String externalData) {
        try {
            RefreshCreditLimitContext refreshCreditLimitContext = JSONObject.parseObject(externalData, RefreshCreditLimitContext.class);
            DbKeyThreadlocalStore.setBankThreadLocal(refreshCreditLimitContext.getBank());
            if (StringUtils.isNotBlank(refreshCreditLimitContext.getDateBetween())) {
                List<Date> dateList = DateUtils.covertHandleDateList(refreshCreditLimitContext.getDateBetween());
                dateList.forEach(date -> {
                    // 根据日期更新
                    List<CreditInfo> creditInfos = creditInfoService.queryByCreditAt(date);
                    handlerCreditLimit(creditInfos, refreshCreditLimitContext);
                });
            }

            if (CollectionUtils.isNotEmpty(refreshCreditLimitContext.getUidList())) {
                List<CreditInfo> creditInfos = creditInfoService.queryCreditInfoListByUid(refreshCreditLimitContext.getUidList());
                handlerCreditLimit(creditInfos, refreshCreditLimitContext);
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }

    private void handlerCreditLimit(List<CreditInfo> creditInfos, RefreshCreditLimitContext refreshCreditLimitContext) {
        List<CreditInfo> needRefreshLimit = new ArrayList<>();
        List<CreditInfo> notShareGroupCreditInfo = creditInfos.stream().filter(info -> StringUtils.isBlank(info.getShareGroup())).collect(Collectors.toList());
        needRefreshLimit.addAll(notShareGroupCreditInfo);

        List<CreditInfo> isShareGroupCreditInfo = creditInfos.stream().filter(info -> StringUtils.isNotBlank(info.getShareGroup())).collect(Collectors.toList());
        needRefreshLimit.forEach(info -> {
            availableLimitRefresh(refreshCreditLimitContext.getBank(), info.getUid(), BigDecimal.ZERO, refreshCreditLimitContext.getAssetId());
        });

        Map<String, List<CreditInfo>> shareGroupCollect = isShareGroupCreditInfo.stream().collect(groupingBy(CreditInfo::getShareGroup));
        for (Map.Entry<String, List<CreditInfo>> stringListEntry : shareGroupCollect.entrySet()) {
            String key = stringListEntry.getKey();
            List<String> assetIdList = standardGrayChecker.queryAssetIdByShareGroup(refreshCreditLimitContext.getBank(), key);
            String assetId = CollectionUtils.isNotEmpty(assetIdList) ? assetIdList.get(0) : null;
            stringListEntry.getValue().forEach(info -> {
                availableLimitRefresh(refreshCreditLimitContext.getBank(), info.getUid(), BigDecimal.ZERO, assetId);
            });
        }
    }

    private void availableLimitRefresh(String bank, String uid, BigDecimal amount, String assetId) {
        ICreditLimitService analysisService = ServiceSupportUtils.getAnalysisService(creditAvailableLimitServices, BankEnum.valueOf(bank), defaultCreditAvailableLimitService);
        analysisService.availableLimitRefresh(bank, uid, amount, assetId);
    }

}
