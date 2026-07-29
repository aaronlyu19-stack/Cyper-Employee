package cn.caijiajia.lendengine.client.delegator;

import cn.caijiajia.feecalculator.common.bo.StagePlanBo;
import cn.caijiajia.feecalculator.common.req.LendingTrialReq;
import cn.caijiajia.feecalculator.common.resp.LendingTrialResp;
import cn.caijiajia.feecalculator.common.resp.calc.CalcPlanIrrResp;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/08/07.
 */
@FeignClient(value = "feecalculator", path = "/feecalculator")
public interface FeeCalculatorDelegator {

    /**
     * 获取借款试算
     *
     * @param lendingTrialReq 借款试算参数
     * @return 借款试算返回
     */
    @PostMapping(value = "/lendTrial")
    LendingTrialResp getLendTrial(@RequestBody LendingTrialReq lendingTrialReq);

    /**
     * 获取综合年化成本
     *
     * @param stagePlanBosReq 分期计划集合
     * @return 计算结果
     */
    @PostMapping({"/calc/plan/irr"})
    CalcPlanIrrResp calcPlanIRR(@RequestBody List<StagePlanBo> stagePlanBosReq);

}
