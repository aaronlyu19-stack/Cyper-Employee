package cn.caijiajia.hbloandeal.service.legacy;

import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountLimitsService;
import cn.caijiajia.hbloandeal.service.memoization.account.AccountService;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.lendengine.common.bo.BizTypeLimit;
import cn.caijiajia.lendengine.common.bo.LimitComponent;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loan.proxy.LoanCustomerFeignClientProxy;
import cn.caijiajia.loanproduct.common.Resp.LimitResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author Terry
 * @date 2019/11/7
 */
@Service
public class LegacyUserLimitService {
    @Autowired
    private LoanCustomerFeignClientProxy loanCustomerFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountLimitsService accountLimitsService;

    /**
     * 获取额度信息
     *
     * @param uid
     * @return
     */
    public LimitResp getLimitInfo(String uid) {
        CustomerResp customerResp = loanCustomerFeignClient.getCustomerByUid(uid);
        Integer totalAmount = customerResp == null ? 0 : LPUtils.nvl(customerResp.getCreditLimit(), 0);
        Integer availableAmount = customerResp == null ? 0 : LPUtils.nvl(customerResp.getAvailableLimit(), 0);

        //获取账户信息
        List<String> businessTypes = Lists.newArrayList(
                BusinessTypeEnum.TRAFFIC_TRANSFER.name(),
                BusinessTypeEnum.TT_CASH.name(),
                BusinessTypeEnum.HB_IMPREST.name());
        if (AppVersionConfig.supported(AppVersionEnum.HUGE_LOAN, configs)) {
            businessTypes.add(BusinessTypeEnum.HUGE_LOAN.name());
        }

        //是否支持还享花
        if (AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs)) {
            businessTypes.add(BusinessTypeEnum.ENJOY_PAY.name());
        }

        List<AccountResp> accounts = accountService.listAccountLimits(uid, businessTypes);
        if (accounts != null) {
            Integer hugeLoanTotalAmount = 0, hugeLoanAvailableAmount = 0;
            Integer ttTotalAmount = 0, ttAvailableAmount = 0;
            Integer ttCashTotalAmount = 0, ttCashAvailableAmount = 0;
            Integer enjoyPayTotalAmount = 0, enjoyPayAvailableAmount = 0;
            Integer imprestTotalAmount = 0, imprestAvailableAmount = 0;

            for (AccountResp accountResp : accounts) {
                if (BusinessTypeEnum.TRAFFIC_TRANSFER.toString().equals(accountResp.getBusinessType())) {
                    if (accountResp.getLimit() != null) {
                        ttTotalAmount += accountResp.getLimit();
                    }
                    if (accountResp.getAvailableLimit() != null && accountResp.getAvailableLimit() > 0) {
                        ttAvailableAmount += accountResp.getAvailableLimit();
                    }
                } else if (BusinessTypeEnum.TT_CASH.name().equals(accountResp.getBusinessType())) {
                    if (accountResp.getLimit() != null) {
                        ttCashTotalAmount += accountResp.getLimit();
                    }
                    if (accountResp.getAvailableLimit() != null && accountResp.getAvailableLimit() > 0) {
                        ttCashAvailableAmount += accountResp.getAvailableLimit();
                    }
                } else if (BusinessTypeEnum.HUGE_LOAN.name().equals(accountResp.getBusinessType())) {
                    if (accountResp.getLimit() != null) {
                        hugeLoanTotalAmount += accountResp.getLimit();
                    }
                    if (accountResp.getAvailableLimit() != null && accountResp.getAvailableLimit() > 0) {
                        hugeLoanAvailableAmount += accountResp.getAvailableLimit();
                    }
                } else if (BusinessTypeEnum.ENJOY_PAY.name().equals(accountResp.getBusinessType())) {
                    if (accountResp.getLimit() != null) {
                        enjoyPayTotalAmount += accountResp.getLimit();
                    }
                    if (accountResp.getAvailableLimit() != null && accountResp.getAvailableLimit() > 0) {
                        enjoyPayAvailableAmount += accountResp.getAvailableLimit();
                    }
                } else if (BusinessTypeEnum.HB_IMPREST.name().equals(accountResp.getBusinessType())) {
                    if (accountResp.getLimit() != null) {
                        imprestTotalAmount += accountResp.getLimit();
                    }
                    if (accountResp.getAvailableLimit() != null && accountResp.getAvailableLimit() > 0) {
                        imprestAvailableAmount += accountResp.getAvailableLimit();
                    }
                }
            }

            totalAmount += ttTotalAmount + ttCashTotalAmount + hugeLoanTotalAmount + enjoyPayTotalAmount + imprestTotalAmount;
            availableAmount += ttAvailableAmount + ttCashAvailableAmount + hugeLoanAvailableAmount + enjoyPayAvailableAmount + imprestAvailableAmount;
        }
        return LimitResp.builder()
                .availableAmount(availableAmount)
                .totalAmount(totalAmount)
                .build();
    }

    public LimitResp getLimitInfoV2(String uid) {
        LimitDetailResp limitDetailResp = accountLimitsService.calcLimitDetail(uid, AppVersionConfig.supported(AppVersionEnum.HUGE_LOAN, configs));
        if (limitDetailResp == null) {
            limitDetailResp = LimitDetailResp.builder().totalLimit(LimitComponent.builder().limit(0).availableLimit(0).build()).build();
        }
        Integer totalAmount = limitDetailResp.getTotalLimit().getLimit();
        Integer availableAmount = limitDetailResp.getTotalLimit().getAvailableLimit();

        if (!AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs)) {
            BizTypeLimit enjoyPayLimit = LimitDetailResp.getBizTypeLimit(limitDetailResp, BizTypeCode.ENJOY_PAY.name());
            totalAmount = totalAmount - (enjoyPayLimit.getTotalLimit().getLimit() == null ? 0 : enjoyPayLimit.getTotalLimit().getLimit());
            availableAmount = availableAmount - (enjoyPayLimit.getTotalLimit().getAvailableLimit() == null ? 0 : enjoyPayLimit.getTotalLimit().getAvailableLimit());
        }

        return LimitResp.builder()
                .totalAmount(totalAmount)
                .availableAmount(availableAmount)
                .build();
    }
}
