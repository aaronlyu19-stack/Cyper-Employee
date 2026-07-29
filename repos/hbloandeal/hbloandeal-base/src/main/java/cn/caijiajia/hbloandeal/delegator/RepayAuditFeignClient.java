package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.repayfront.common.req.repayaudit.RepayAuditPreSubmitReq;
import cn.caijiajia.repayfront.common.req.repayaudit.RepayAuditSubmitReq;
import cn.caijiajia.repayfront.common.resp.repayaudit.RepayAuditPreSubmitResp;
import cn.caijiajia.repayfront.common.resp.repayaudit.RepayAuditSubmitResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author shehong
 * @date 2020-03-06
 */
@FeignClient(name = "repayfront", path = "/repayfront")
public interface RepayAuditFeignClient {

    /**
     * 还款审核预提交
     */
    @PostMapping("/repayAudit/preSubmit")
    RepayAuditPreSubmitResp repayAuditPreSubmit(@RequestBody RepayAuditPreSubmitReq repayAuditPreSubmitReq);

    /**
     * 还款审核提交
     */
    @PostMapping("/repayAudit/submit")
    RepayAuditSubmitResp repayAuditSubmit(@RequestBody RepayAuditSubmitReq repayAuditSubmitReq);
}
