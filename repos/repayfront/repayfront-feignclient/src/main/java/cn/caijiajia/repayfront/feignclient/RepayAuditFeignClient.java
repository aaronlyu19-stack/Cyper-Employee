package cn.caijiajia.repayfront.feignclient;

import cn.caijiajia.repayfront.common.req.repayaudit.*;
import cn.caijiajia.repayfront.common.resp.repayaudit.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

@FeignClient(name = "repayfront", path = "/repayfront/repayAudit")
public interface RepayAuditFeignClient {

    /**
     * 还款审核预提交
     */
    @PostMapping("/preSubmit")
    RepayAuditPreSubmitResp repayAuditPreSubmit(@RequestBody @Valid RepayAuditPreSubmitReq repayAuditPreSubmitReq);

    /**
     * 还款审核提交
     */
    @PostMapping("/submit")
    RepayAuditSubmitResp repayAuditSubmit(@RequestBody @Valid RepayAuditSubmitReq repayAuditSubmitReq);

    /**
     * 还款审核结果查询
     */
    @PostMapping("/result")
    RepayAuditResultResp repayAuditResult(@RequestBody @Valid RepayAuditResultReq req);

    /**
     * 审核白名单信息获取
     */
    @PostMapping("/whiteList/get")
    RepayAuditWhiteListGetResp whiteListGet(@RequestBody @Valid RepayAuditWhiteListGetReq req);

    /**
     * 白名单信息变更
     */
    @PostMapping("/whiteList/update")
    RepayAuditWhiteListUpdateResp whiteListUpdate(@RequestBody @Valid RepayAuditWhiteListUpdateReq req);
}
