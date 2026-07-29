package cn.caijiajia.channelcore.integration.http.feign.riskbizcore;

import cn.caijiajia.channelcore.integration.http.feign.auditcore.AuditApiReq;
import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "riskbizcore", path = "/riskbizcore")
public interface RiskbizcoreFeignClient {

    @PostMapping("/api/audit")
    JSONObject auditApiAccess(@RequestBody AuditApiReq req);

    @PostMapping("/action/syncAudit")
    RiskAuditResult auditAction(@RequestBody AuditActionBo req);
    
    @PostMapping("/api/realName")
    AuditRealNameAuthentiResp realName(@RequestBody AuditRealNameAuthentiReq req);
}
