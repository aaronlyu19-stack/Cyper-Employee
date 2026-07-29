package cn.caijiajia.channelcoreapi.integration.riskbizcore.feignclient;

import cn.caijiajia.riskbizcore.common.bo.AuditActionBo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 风控bizcore feign客户端
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
@FeignClient(name = "riskbizcore", path = "/riskbizcore")
public interface RiskBizCoreFeignClient {

    /**
     * 提交风控撞库审核
     *
     * @param auditApiReq 请求参数
     * @return 撞库结果
     */
    @PostMapping("/api/audit")
    AuditApiResp auditApiAccess(@RequestBody AuditApiReq auditApiReq);

    /**
     * API风险期数
     *
     * @param req 请求参数
     * @return 支持期数
     */
    @PostMapping("/action/syncAudit")
    RiskAuditResp auditAction(@RequestBody AuditActionBo req);

    /**
     * 实名认证
     *
     * @param req 请求参数
     * @return 实名认证结果
     */
    @PostMapping("/api/realName")
    AuditRealNameAuthentiResp realName(@RequestBody AuditRealNameAuthentiReq req);
}
