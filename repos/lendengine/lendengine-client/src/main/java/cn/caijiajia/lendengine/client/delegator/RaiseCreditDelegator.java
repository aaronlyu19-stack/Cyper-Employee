package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.raisecredit.common.resp.AuditStatusResp;
import cn.caijiajia.raisecredit.common.resp.LightAuditDetailResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Created by zengxiaojie on 2019/08/01.
 */
@FeignClient(value = "raisecredit", path = "/raisecredit")
public interface RaiseCreditDelegator {

    @GetMapping("/getAuditStatus")
    AuditStatusResp getAuditStatus(@RequestParam("uid") String uid);

    @GetMapping("/getUserCreditLimit/{uid}")
    LightAuditDetailResp getUserCreditLimit(@PathVariable("uid") String uid);

    @GetMapping("/idCardValid/{uid}")
    String checkIdCardValid(@PathVariable("uid") String uid);


}
