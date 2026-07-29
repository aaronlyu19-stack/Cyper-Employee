package cn.caijiajia.lendengine.verify;

import cn.caijiajia.lendengine.bo.LendPlanResp;
import cn.caijiajia.lendengine.constant.CommonRequestParametersEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LoanMapService;
import cn.caijiajia.lendengine.service.lend.v4.constants.LendPhaseConstants;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lendplan.LendPlanOptimizationManage;
import cn.caijiajia.lendengine.verify.bo.VerifyResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

import static cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req.CHECK_SCENE;

/**
 * 营销方案校验
 *
 * @author 付晓飞
 * @date 2023/6/2 4:37 下午
 */
@Component
public class CustomerStrategyVerify {

    @Autowired
    private LoanMapService loanMapService;

    @Autowired
    private LendPlanOptimizationManage lendPlanOptimizationManage;

    public VerifyResult lendAmountVerify(LendApplyCommitContext lendApplyCommitContext, Integer targetLendAmount) {
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        LendApplyCommitInput input = lendApplyCommitContext.getInput();
        req.setLendType(input.getLendType());
        req.setPhase(LendPhaseConstants.KEY_LEND_SUBMIT);
        req.setBizSerial(input.getBizSerial());
        req.setUid(input.getUid());
        req.setBizType(input.getBizType());
        req.setLendAmount(targetLendAmount);
        req.setProductCd(input.getProductCd());
        req.setScene(CHECK_SCENE);
        req.setStage(input.getStage());
        req.setCustomerLimitSupport(false);
        Map<String, Object> requestParam = lendApplyCommitContext.getLendApplyBo().getRequestParam();
        String requestChannel = CommonRequestParametersEnum.getParametersByParamLocalKey(CommonRequestParametersEnum.REQUEST_CHANNEL, requestParam).map(Object::toString).orElse(null);
        Integer borrowVersion = CommonRequestParametersEnum.getParametersByParamLocalKey(CommonRequestParametersEnum.OFFLINE_PB, requestParam)
                .map(x -> Integer.parseInt(x.toString())).orElse(null);

        Integer appVersion = CommonRequestParametersEnum.getParametersByParamLocalKey(CommonRequestParametersEnum.IV, requestParam)
                .map(x -> Integer.parseInt(x.toString())).orElse(null);
        loanMapService.lendSolutionCheckReduce(input.getUid(), input.getBizSerial());
        LendPlanResp lendPlanResp = lendPlanOptimizationManage.callLendPlan(req, requestChannel, borrowVersion, appVersion, System.currentTimeMillis());
        if (lendPlanResp.getCheckPass()) {
            return VerifyResult.success();
        }
        return VerifyResult.fail(lendPlanResp.getCheckMsg());
    }

}
