package cn.caijiajia.hbloandeal.delegator;

import cn.caijiajia.riskaccountengine.common.resp.GetLimitResp;
import cn.caijiajia.riskaccountengine.common.resp.limit.GetLimitDetailResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "riskaccountengine", path = "/riskaccountengine")
public interface RiskaccountengineFeignClient {

    @GetMapping(value = "/limits")
    List<GetLimitResp> listLimits(@RequestParam(value = "uid") String uid,
                                  @RequestParam(value = "businessTypes", required = false) List<String> businessTypes,
                                  @RequestParam(value = "requireMarketLimit", required = false) Boolean requireMarketLimit);

    @GetMapping("/limitDetail")
    GetLimitDetailResp getLimitDetail(@RequestParam(value = "uid") String uid,
                                      @RequestParam(value = "showHugeLoan", required = false) Boolean showHugeLoan);
}
