package cn.caijiajia.lendengine.lendapply.bizflow.process.resume.dolend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.service.impl.function.LendengineFunctions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 放款失败异常拦截
 *
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_DO_LEND_FAILED_EXCEPTION_BLOCK)
public class BfLendApplyDoLendFailedExceptionBlockModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private LendengineFunctions functions;

    @Override
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();

        if (!functions.isAllStageOrderFailed(lendApplyBo.getStageOrderNo())) {
            return createPausedProcessResult("bankGateway存在订单非失败状态：" + lendApplyBo.getStageOrderNo());
        }

        return createSuccessProcessResult();
    }
}
