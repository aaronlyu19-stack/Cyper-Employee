package cn.caijiajia.lendengine.lendapply.bizflow.process.deprecate;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.util.LendStatusConditionUtils;
import cn.caijiajia.lendengine.service.lendapply.LendApply;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import static cn.caijiajia.lendengine.lendapply.service.entrance.LendApplyEntranceBuilder.checkMatchLendStatus;

/**
 * @author liMingLiang
 */
@Slf4j
//@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_TERMINATE_PREVIOUS_CHECK)
public class BfLendApplyTerminatePreviousCheckModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyCommitInput input = context.getInput();

        LendApply lendApply = facadeLendApplyRepository.getLendApply(input.getBizSerial(), true);
        LendRecord lendRecord = lendApplyProxyRepository.safetyFetchLendRecordByLendApply(input.getBizSerial(), lendApply);
        checkMatchLendStatus(input.getBizSerial(), lendRecord, LendStatusConditionUtils.LEND_STATUS_SET_FOR_LEND_COMMIT_STEP_SUCCESS_COMPLETED);

        String lendRecordBizSerial = lendApply.getExtField().get(LendApplyExtFieldConstants.KEY_LEND_RECORD_BIZ_SERIAL).toString();
        if (!StringUtils.equals(lendRecord.getBizSerial(), lendRecordBizSerial)) {
            throw ExceptionUtils.newClientException(ErrorRspCode.LEND_PARAM_NOT_MATCH, lendRecordBizSerial, lendRecord.getBizSerial());
        }
        return createSuccessProcessResult();
    }
}
