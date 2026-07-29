package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.auditcore.common.req.AuditReq;
import cn.caijiajia.auditcore.common.resp.AuditResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author handian
 * @Date 2022/3/8 15:18
 * @Description:
 */
@FeignClient(value="riskbizcore", path = "/riskbizcore")
public interface AntiFraudFeignClientDelegator {

    @PostMapping("/antiFraud/trade")
    AuditResp antiFraudTrade(@RequestBody AuditReq req);

}
