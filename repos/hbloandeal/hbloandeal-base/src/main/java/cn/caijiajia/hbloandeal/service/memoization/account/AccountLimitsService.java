package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.hbloandeal.delegator.RiskaccountengineFeignClient;
import cn.caijiajia.lendengine.common.resp.LimitDetailResp;
import cn.caijiajia.riskaccountengine.common.resp.limit.GetLimitDetailResp;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AccountLimitsService {

    @Autowired
    private RiskaccountengineFeignClient riskaccountengineFeignClient;

    @Autowired
    private ModelMapper modelMapper;

    /**
     * 获取个账户额度详情
     *
     * @param uid
     * @param showHugeLoan
     * @return
     */
    public LimitDetailResp calcLimitDetail(String uid, Boolean showHugeLoan) {
        GetLimitDetailResp limitDetail = riskaccountengineFeignClient.getLimitDetail(uid, showHugeLoan);
        LimitDetailResp limitDetailResp = LimitDetailResp.builder().build();
        if (null == limitDetail){
            limitDetailResp.setTotalLimit(cn.caijiajia.lendengine.common.bo.LimitComponent.builder()
                    .availableLimit(0)
                    .limit(0)
                    .build());
            return limitDetailResp;
        }
        modelMapper.map(limitDetail, limitDetailResp);
        return limitDetailResp;
    }

}
