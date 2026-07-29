package cn.caijiajia.fundcore.feign.repayengine;

import cn.caijiajia.feignclient.RepayFeignClient;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RepayEngineFeignClient {
    @Autowired
    private RepayFeignClient repayFeignClient;

    public RepayApplySubmitResp repayApply(RepayApplySubmitReq req) {
        return repayFeignClient.repayApply(req);
    }
}
