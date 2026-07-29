package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeeRateInfoService extends AbstractMemoizationService<AccountQueryReq, List<AccountQueryResp>> {

    @Autowired
    private LoanAccountFeignClientProxy loanAccountFeignClient;

    @Override
    protected List<AccountQueryResp> calculation(AccountQueryReq req) {
        return loanAccountFeignClient.queryAccounts(req);
    }
}
