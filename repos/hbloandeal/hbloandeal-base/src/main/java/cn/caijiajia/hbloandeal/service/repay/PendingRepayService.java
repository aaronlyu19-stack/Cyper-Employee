package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.common.resp.PendingRepayInfoResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PendingRepayService {

    @Autowired
    private PendingRepayV2Service pendingRepayV2Service;

    @BizAopSlice(scenario = BizScenario.LOAD_PACK_REPAY_LIST)
    public PendingRepayInfoResp getPendingRepaymentInfo() {
        return pendingRepayV2Service.getPendingRepaymentInfo();
    }
}

