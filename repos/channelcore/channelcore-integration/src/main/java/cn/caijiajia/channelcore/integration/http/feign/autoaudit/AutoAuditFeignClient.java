package cn.caijiajia.channelcore.integration.http.feign.autoaudit;

import cn.caijiajia.autoaudit.common.req.UserMd5Req;
import cn.caijiajia.autoaudit.common.resp.UserMd5Resp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@FeignClient(name ="autoaudit", path = "/autoaudit")
public interface AutoAuditFeignClient {

    @PostMapping("/verifyUser")
    UserMd5Resp verifyUser(@RequestBody UserMd5Req req);
}
