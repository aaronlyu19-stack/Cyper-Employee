package cn.caijiajia.lendengine.lendapply.service.route.reselectbank.service;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.decider.base.AbstractSimpleOutputLendApplyReselectBankDecider;
import cn.caijiajia.lendengine.lendapply.service.route.reselectbank.dto.SimpleLendApplyReselectBankDecideInput;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class ReselectBankDeciderService {

    private static final String ERROR_DESC_COMMON = "借款参数校验出现异常，校验未通过";

    public <T extends SimpleLendApplyReselectBankDecideInput> SimpleLendApplyPredicateOutput simpleDecide(AbstractSimpleOutputLendApplyReselectBankDecider<T> decider, LendApplyCommitContext context) {
        try {
            T input = decider.assemblePredicateInput(context);
            SimpleLendApplyPredicateOutput output = decider.verify(input);
            arrangeOutput(output);
            return output;
        } catch (CjjClientException | cn.caijiajia.framework.exceptions.CjjClientException e) {
            LELog.warn(log, e, () -> ERROR_DESC_COMMON);
            return buildPredicateOutputForBlocked(e);
        } catch (Exception e) {
            LELog.warn(log, e, () -> ERROR_DESC_COMMON);
            return buildPredicateOutputForBlocked(e);
        }
    }

    private void arrangeOutput(SimpleLendApplyPredicateOutput output) {
        if (!output.isValid() && output.getBlockScenePayload() == null) {
            output.setBlockScenePayload(MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.COMMON_ERROR_CODE_WITHOUT_DESC));
        }
    }
}
