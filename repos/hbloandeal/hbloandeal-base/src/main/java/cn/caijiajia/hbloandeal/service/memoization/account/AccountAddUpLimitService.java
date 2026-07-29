package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by Terry on 2019/4/19.
 */
@Slf4j
@Service
public class AccountAddUpLimitService {

    @Autowired
    private AccountService accountService;

    @Autowired
    private AccountTransformService accountTransformService;

    private final Map<String, String> heavyLightBizTypeMap = new HashMap<String, String>(){
        {
            this.put(BusinessTypeEnum.BALANCE_TRANSFER.toString(), BusinessTypeEnum.TRAFFIC_TRANSFER.toString());
            this.put(BusinessTypeEnum.CASH.toString(), BusinessTypeEnum.TT_CASH.toString());
        }
    };

    public List<Map> listAccountLimitMaps(String uid, List<String> businessTypes) {
        return listAddUpLimitAccountMaps(uid, businessTypes, false);
    }

    public List<Map> listAddUpLimitAccountMaps(String uid, List<String> businessTypes, boolean loadFeeRate) {
        List<AccountResp> accountRespList = listAccounts(uid, businessTypes, loadFeeRate);
        return accountTransformService.transformToAccountMapList(accountRespList);
    }

    public List<Account> listAccountObj(String uid, List<String> businessTypes, boolean loadFeeRate) {
        List<AccountResp> accountResps = listAccounts(uid, businessTypes, loadFeeRate);
        return accountTransformService.transformAccountObjList(accountResps);
    }

    public List<AccountResp> listAccounts(String uid, List<String> clientBusinessTypes, boolean loadFeeRate) {
        if (CollectionUtils.isEmpty(clientBusinessTypes)) {
            clientBusinessTypes = Lists.newArrayList(
                    BusinessTypeEnum.BALANCE_TRANSFER.toString(),
                    BusinessTypeEnum.CASH.toString(),
                    BusinessTypeEnum.CREDIT_TRANSACTION.toString());
        }

        List<String> allBizTypes = Lists.newArrayList(clientBusinessTypes);
        for (Map.Entry<String, String> pair : heavyLightBizTypeMap.entrySet()) {
            String heavyBizType = pair.getKey();
            String lightBizType = pair.getValue();

            if (allBizTypes.contains(heavyBizType)) {
                allBizTypes.add(lightBizType);
            }
        }

        List<AccountResp> accounts = accountService.listAccounts(uid, allBizTypes, loadFeeRate);
        Map<String, AccountResp> accountMap = Maps.uniqueIndex(accounts, new Function<AccountResp, String>() {
            @Override
            public String apply(AccountResp input) {
                return input.getBusinessType();
            }
        });

        List<AccountResp> addUpLimitAccounts = Lists.newArrayList();
        for (String heavyBizType : clientBusinessTypes) {
            String lightBizType = heavyLightBizTypeMap.get(heavyBizType);

            AccountResp heavyAccount = accountMap.get(heavyBizType);
            AccountResp lightAccount = accountMap.get(lightBizType);
            AccountResp addUpLimitAccount;
            if (heavyAccount == null || lightAccount == null) {
                addUpLimitAccount = LPUtils.nvl(heavyAccount, lightAccount);
            } else {
                addUpLimitAccount = mergeHeavyLightAccounts(heavyAccount, lightAccount);
            }

            if (addUpLimitAccount != null) {
                addUpLimitAccount.setBusinessType(heavyBizType);
                addUpLimitAccounts.add(addUpLimitAccount);
            }
        }
        return addUpLimitAccounts;
    }

    private AccountResp mergeHeavyLightAccounts(AccountResp heavyAccount, AccountResp lightAccount) {
        Integer availableLimit = mergeHeavyLightLimits(heavyAccount.getAvailableLimit(), lightAccount.getAvailableLimit());
        Integer limit = mergeHeavyLightLimits(heavyAccount.getLimit(), lightAccount.getLimit());
        Integer usedLimit = mergeHeavyLightLimits(heavyAccount.getUsedLimit(), lightAccount.getUsedLimit());
        Date d1 = heavyAccount.getCreatedAt();
        Date d2 = lightAccount.getCreatedAt();

        heavyAccount.setCreatedAt(d1.compareTo(d2) < 0 ? d1 : d2);
        heavyAccount.setAvailableLimit(availableLimit);
        heavyAccount.setLimit(limit);
        heavyAccount.setUsedLimit(usedLimit);
        return heavyAccount;
    }

    private Integer mergeHeavyLightLimits(Integer heavyLimit, Integer lightLimit) {
        return LPUtils.nvl(heavyLimit, 0) + LPUtils.nvl(lightLimit, 0);
    }

    public Account getBTAccountObjWithFeeRate(String uid) {
        return getAccountObjWithFeeRate(uid, BusinessTypeEnum.BALANCE_TRANSFER.toString());
    }

    public Account getAccountObjWithFeeRate(String uid, String clientBusinessType) {
        List<Account> accounts = listAccountObjWithFeeRate(uid, Lists.newArrayList(clientBusinessType));
        if (CollectionUtils.isEmpty(accounts)) {
            return null;
        }

        return accounts.get(0);
    }

    public List<Account> listAccountObjWithFeeRate(String uid, List<String> businessTypes) {
        return listAccountObj(uid, businessTypes, true);
    }

    public Account getBusinessTypeAccount(String uid, String businessType) {
        if (StringUtils.isEmpty(businessType)) {
            return null;
        }
        List<AccountResp> accountResps = accountService.listAccounts(uid, Lists.newArrayList(businessType), true);
        log.info("getBusinessTypeAccount:{}", JSON.toJSONString(accountResps));
        List<Account> accounts = accountTransformService.transformAccountObjList(accountResps);
        if (CollectionUtils.isEmpty(accounts)) {
            return null;
        }
        return accounts.get(0);
    }

}
