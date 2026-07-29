package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.riskbizcore.common.req.RiskBizBlockReq;
import cn.caijiajia.riskbizcore.common.resp.RiskBizBlockResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Author: zhaoyakun
 * @CreateTime: 2019-07-24 15:45
 * @Description: 风险阻断
 */
@FeignClient(name = "riskbizcore", path = "/riskbizcore")
public interface RiskBizCoreFeignClient {

    /**
     * 风险阻断接口
     */
    @PostMapping("/riskBizBlock")
    RiskBizBlockResp riskBizBlock(@RequestBody RiskBizBlockReq riskBizBlockReq);
}
