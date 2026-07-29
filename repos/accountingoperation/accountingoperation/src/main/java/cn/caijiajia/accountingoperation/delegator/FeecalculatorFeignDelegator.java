package cn.caijiajia.accountingoperation.delegator;

import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderCalculateReq;
import cn.caijiajia.feecalculator.common.resp.adjust.order.AdjustOrderCalculateResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * date 2019/7/30
 * time 下午4:37
 *
 * @author lilongsheng
 */
@FeignClient(value = "feecalculator", path = "/feecalculator")
public interface FeecalculatorFeignDelegator {
    @PostMapping(value = "/adjustOrder/calculate")
    AdjustOrderCalculateResp adjustOrderCalculate(@RequestBody AdjustOrderCalculateReq adjustOrderCalculateReq);
}
