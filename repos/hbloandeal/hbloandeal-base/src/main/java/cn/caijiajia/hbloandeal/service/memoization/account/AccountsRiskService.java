package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.hbloandeal.delegator.RiskaccountengineFeignClient;
import cn.caijiajia.hbloandeal.service.memoization.AbstractMemoizationService;
import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import lombok.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountsRiskService extends AbstractMemoizationService<AccountsRiskService.Req, List<GetLimitResp>> {

    @Autowired
    private RiskaccountengineFeignClient riskaccountengineFeignClient;

    @Override
    protected List<GetLimitResp> calculation(AccountsRiskService.Req req) {
        return riskaccountengineFeignClient.listLimits(req.getUid(), req.getBusinessTypeList(),req.isRequireMarketLimit());
    }

    @Setter
    @Getter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Req {
        private String uid;
        private List<String> businessTypeList;
        private boolean requireMarketLimit;
    }
}
