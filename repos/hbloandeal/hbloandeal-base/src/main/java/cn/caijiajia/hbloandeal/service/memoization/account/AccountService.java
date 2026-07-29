package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.loan.common.req.GetAccountReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName AccountService
 * @Author wangzhenbin
 * @Date 2019/6/18 7:20 PM
 * @Version 1.0
 **/
@Service
public class AccountService {

    @Autowired
    private AccountsMemoizationService accountsMemoizationService;

    public List<AccountResp> listAccounts(String uid, List<String> businessTypeList, boolean loadFeeRate) {
        GetAccountReq getAccountReq = new GetAccountReq();
        getAccountReq.setUid(uid);
        getAccountReq.setAddUpLimit(false);
        getAccountReq.setBusinessTypes(businessTypeList);
        return listAccounts(getAccountReq, loadFeeRate);
    }

    public List<AccountResp> listAccounts(GetAccountReq getAccountReq, boolean loadFeeRate) {
        AccountsMemoizationService.Req req = AccountsMemoizationService.Req.builder()
                .accountReq(getAccountReq)
                .loadFeeRate(loadFeeRate)
                .build();
        return accountsMemoizationService.get(req);
    }

    public AccountResp getAccountLimit(String uid, String businessType) {
        return getAccount(uid, businessType, false);
    }

    public AccountResp getAccount(String uid, String businessType, boolean loadFeeRate) {
        List<String> businessTypeList = new ArrayList<>();
        businessTypeList.add(businessType);

        List<AccountResp> accountList = listAccounts(uid, businessTypeList, loadFeeRate);
        if (CollectionUtils.isEmpty(accountList)) {
            return null;
        }

        return accountList.get(0);
    }

    public List<AccountResp> listAccountLimits(String uid, List<String> businessTypeList) {
        return listAccounts(uid, businessTypeList, false);
    }


    public List<AccountResp> listAccountLimits(String uid) {
        return listAccountLimits(uid, null);
    }

    public List<AccountResp> listAccountLimits(GetAccountReq getAccountReq, boolean loadFeeRate) {
        return listAccounts(getAccountReq, loadFeeRate);
    }
}
