package cn.caijiajia.fundcore.feign.riskbizcore;

import cn.caijiajia.fundcore.bo.riskbizcore.RiskLoanAuditResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author 黄士民
 * @date 2024/10/15 17:47
 */
@FeignClient(value = "riskbizcore", path = "/riskbizcore")
public interface FundRiskBizCoreFeignClient {

    @GetMapping(value = "/loan/query")
    RiskLoanAuditResp queryLoanParam(@RequestParam(value = "orderNo") String orderNo);
}
