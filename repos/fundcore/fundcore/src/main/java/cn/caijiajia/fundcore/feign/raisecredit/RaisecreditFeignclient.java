package cn.caijiajia.fundcore.feign.raisecredit;

import cn.caijiajia.fundcore.feign.raisecredit.req.AuditStatusResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "raisecredit", path = "/raisecredit")
public interface RaisecreditFeignclient {
    @RequestMapping(value = "/getAuditStatus", method = RequestMethod.GET)
    AuditStatusResp selectAuditStatus(@RequestParam(value = "uid") String uid);

}
