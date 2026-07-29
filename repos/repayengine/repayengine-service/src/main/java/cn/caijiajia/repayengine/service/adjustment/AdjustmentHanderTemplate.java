package cn.caijiajia.repayengine.service.adjustment;

import cn.caijiajia.repayengine.client.feign.RiskAccountEngineClient;
import cn.caijiajia.repayengine.domain.bo.adjustment.HeavyAssetAdjustmentBo;
import cn.caijiajia.riskaccountengine.common.req.UpdateAvailableLimitReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public abstract class AdjustmentHanderTemplate {

    @Autowired
    private RiskAccountEngineClient riskAccountEngineClient;

    public abstract void adjustmentHandler(List<HeavyAssetAdjustmentBo> heavyAssetAdjustmentBoList, String repayApplyNo, String uid, String businessType);

    protected void doAdjustment(UpdateAvailableLimitReq req) {
        riskAccountEngineClient.repay(req);
    }


}
