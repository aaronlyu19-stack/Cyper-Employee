package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.bankroute.constants.BizDecisionBankRouteElementEnum;
import cn.caijiajia.lendengine.service.lend.light.LightLendFunctionService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowLendService;
import cn.caijiajia.lendengine.service.lend.v3.bizflow.util.LendRouteV3Constants;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 轻资产路由前置节点
 * | 如有以下场景之一，置轻资产路由标识为false，返回该节点结果成功
 * - 预借款
 * - API
 * - 轮询
 * - 非首次路由
 * - 极速借款
 * | 若以上场景都不符合，置轻资产路由标识为true，整理以下输入项：
 * - uid
 * - decision_req_actualAnnualFeeRate（券后年利）
 * - decision_lend_amount(用户借款金额)
 * - r_pricing_r_StageAnnualRate(用户选择期数)
 * - repayTyp(还款方式)
 * - 用户券
 *
 * @author fuxiaofei
 * at 2022/5/11 3:58 下午
 */
@Service
public class PreLightRouteBottomService extends BizFlowLendService {

    @Autowired
    private LightLendFunctionService lightLendFunctionService;

    @Override
    public String getBizNodeName() {
        return "轻资产路由前置节点";
    }

    @Override
    public ProcessResult doProcessAction(ProcessContext<LendRouteContextV3> processContext, LendRouteContextV3 lendRouteContextV3) {
        // 整理输入项
        // 头寸信息
        Map<String, Integer> lightBankTcStatus = lightLendFunctionService.bankTcStatus();
        processContext.getFacts().putAll(lightBankTcStatus);
        // 其他输入项
        processContext.getFacts().put(LendRouteV3Constants.LIGHT_OUT_ROUTE_DECISION_STAGE, lendRouteContextV3.getLendRouteBoV3().getStage());
        processContext.getFacts().put(LendRouteV3Constants.LIGHT_OUT_ROUTE_DECISION_ACTUAL_ANNUAL_FEE_RATE, processContext.getFacts().get(BizDecisionBankRouteElementEnum.ACTUAL_ANNUAL_FEE_RATE.getKey()));
        processContext.getFacts().put(LendRouteV3Constants.LIGHT_OUT_ROUTE_DECISION_LEND_AMOUNT, lendRouteContextV3.getLendRouteBoV3().getLendAmount());
        return createSuccessProcessResult();
    }


}
