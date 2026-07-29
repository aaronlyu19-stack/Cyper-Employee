package cn.caijiajia.channelcore.integration.http.feign.auditcore;

import com.alibaba.fastjson.JSONObject;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "auditcore", path = "/auditcore")
public interface AuditCoreFeignClient {

    @PostMapping("/api/audit")
    JSONObject auditApiAccess(@RequestBody AuditApiReq req);
}
