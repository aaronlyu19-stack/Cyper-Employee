package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.loan.common.req.GetAccountReq;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Created by Terry on 2019/4/25.
 */
@Service
public class AccountsMemoizationService extends AbstractMemoizationService<AccountsMemoizationService.Req, List<AccountResp>> {


    @Autowired
    private AccountShiftService accountShiftService;


    @Override
    protected List<AccountResp> calculation(Req req) {
        return accountShiftService.accountShift(req.getAccountReq().getUid(), req.getAccountReq().getBusinessTypes(),
                req.getAccountReq().getProductId(), req.getAccountReq().getGroupId(), req.loadFeeRate);
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @EqualsAndHashCode
    public static class Req {
        private GetAccountReq accountReq;
        private boolean loadFeeRate;
    }
}
