package cn.caijiajia.lendengine.lendapply.bizflow.process.resume;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.safetyrpc.client.CreditAccountClient;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_LEND_RESOURCE_CONFIRM)
public class BfLendApplyLendResourceConfirmModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private CreditAccountClient creditAccountClient;

    @Autowired
    private Configs configs;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyCommitInput input = context.getInput();
        confirmAccountLimit(lendApplyBo, input);

        return createSuccessProcessResult();
    }

    private void confirmAccountLimit(LendApplyBo lendApplyBo, LendApplyCommitInput input) {
        String deductLimitSerial = lendApplyBo.fetchAccount().getDeductLimitSerial();
        if (StringUtils.isBlank(deductLimitSerial)) {
            deductLimitSerial = input.getBizSerial();
            lendApplyBo.fetchAccount().setDeductLimitSerial(deductLimitSerial);
        }
        creditAccountClient.deductAvailableLimitConfirm(deductLimitSerial, input.getUid());
    }
}
