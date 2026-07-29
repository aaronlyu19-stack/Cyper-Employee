package cn.caijiajia.lendengine.lendapply.service.predicate.service;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.ILendCommitPredicate;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateInput;
import cn.caijiajia.lendengine.lendapply.service.predicate.dto.base.SimpleLendApplyPredicateOutput;
import cn.caijiajia.lendengine.lendapply.service.predicate.impl.base.ILendApplyDefenderForReselectBankService;
import cn.caijiajia.lendengine.lendapply.util.MonitorAdaptorUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyPredicateOutputBuilder.buildPredicateOutputForBlocked;

/**
 * @author limingliang
 */
@Slf4j
@Service
public class LendApplyPredicateService {

    private static final String ERROR_DESC_COMMON = "借款参数校验出现异常，校验未通过";

    public <T extends SimpleLendApplyPredicateInput> SimpleLendApplyPredicateOutput simplePredicate(ILendApplyDefenderForReselectBankService<T> predicateService, LendApplyCommitInput commitInput, LendApplyBo lendApplyBo) {
        try {
            T predicateInput = predicateService.assemblePredicateInputAfterReselectBank(commitInput, lendApplyBo);
            SimpleLendApplyPredicateOutput output = predicateService.verify(predicateInput);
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

    public <T extends SimpleLendApplyPredicateInput, R extends SimpleLendApplyPredicateOutput> SimpleLendApplyPredicateOutput simplePredicate(ILendCommitPredicate<LendApplyCommitContext, T, R> predicateService, LendApplyCommitContext context) {
        try {
            T input = predicateService.assemblePredicateInput(context);
            SimpleLendApplyPredicateOutput output = predicateService.verify(input);
            arrangeOutput(output);
            return output;
        } catch (CjjClientException | cn.caijiajia.framework.exceptions.CjjClientException e) {
            LELog.warn(log, e, () -> LogPayLoad.of(ERROR_DESC_COMMON, context.getInput().getBizSerial()));
            return buildPredicateOutputForBlocked(e);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of(ERROR_DESC_COMMON, context.getInput().getBizSerial()));
            return buildPredicateOutputForBlocked(e);
        }
    }

    private void arrangeOutput(SimpleLendApplyPredicateOutput output) {
        if (!output.isValid() && output.getBlockScenePayload() == null) {
            output.setBlockScenePayload(MonitorAdaptorUtils.createBlockScenePayload(ErrorRspCode.COMMON_ERROR_CODE_WITHOUT_DESC));
        }
    }
}
