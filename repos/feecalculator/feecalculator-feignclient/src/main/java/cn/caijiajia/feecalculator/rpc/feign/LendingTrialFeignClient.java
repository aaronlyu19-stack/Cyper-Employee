package cn.caijiajia.feecalculator.rpc.feign;

import cn.caijiajia.feecalculator.common.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendingTrialResp;
import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @desc：
 * @date：2019-06-25 16:13
 * @author：lujie
 */
@FeignClient(name = "feecalculator", path = "/feecalculator")
public interface LendingTrialFeignClient {

    /**
     * 放款试算接口
     *
     * @param lendingTrialReq
     */
    @PostMapping(value = "/lendTrial")
    LendingTrialResp getLendTrial(@RequestBody LendingTrialReq lendingTrialReq);

    /**
     * 根据分期计划计算名义、实际年化费率
     * @param stagePlanBos
     * @return
     */
    @PostMapping("/calc/plan/irr")
    CalcPlanIrrResp calcPlanIRR(@RequestBody List<StagePlanBo> stagePlanBos);
}
