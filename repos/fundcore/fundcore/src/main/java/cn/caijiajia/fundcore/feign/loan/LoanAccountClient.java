package cn.caijiajia.fundcore.feign.loan;

import cn.caijiajia.loan.common.req.account.AccountQueryReq;
import cn.caijiajia.loan.common.resp.account.AccountQueryResp;
import cn.caijiajia.loan.proxy.LoanAccountFeignClientProxy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class LoanAccountClient {
    @Autowired
    private LoanAccountFeignClientProxy loanAccountFeign;

    public List<AccountQueryResp> queryAccounts(AccountQueryReq accountQueryReq) {
        return loanAccountFeign.queryAccounts(accountQueryReq);
    }
}
