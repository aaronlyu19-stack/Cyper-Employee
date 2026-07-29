package cn.caijiajia.repayfront.feignclient;

import cn.caijiajia.repayfront.common.req.preauditpolicy.PreAuditPolicyBatchUpdateReq;
import cn.caijiajia.repayfront.common.req.preauditpolicy.PreAuditPolicyListReq;
import cn.caijiajia.repayfront.common.resp.preauditpolicy.PreAuditPolicyBatchUpdateResp;
import cn.caijiajia.repayfront.common.resp.preauditpolicy.PreAuditPolicyListResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 预审规则管理 Feign Client
 *
 * @author repayfront-dev
 * @since 2026-03-05
 */
@FeignClient(name = "repayfront", path = "/repayfront/preAuditPolicy")
public interface PreAuditPolicyFeignClient {

    /**
     * 查询预审规则列表
     *
     * @param req 查询请求
     * @return 规则列表响应
     */
    @PostMapping("/list")
    PreAuditPolicyListResp getPolicyList(@Valid @RequestBody PreAuditPolicyListReq req);

    /**
     * 批量更新预审规则
     *
     * @param req 批量更新请求
     * @return 更新结果响应
     */
    @PostMapping("/batchUpdate")
    PreAuditPolicyBatchUpdateResp batchUpdatePolicy(@Valid @RequestBody PreAuditPolicyBatchUpdateReq req);
}