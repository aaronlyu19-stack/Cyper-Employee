package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.routebank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendapply.service.route.selectbank.SelectBankUtils;
import cn.caijiajia.lendengine.lendapply.util.LeBizUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;

/**
 * @author liMingLiang
 */
@Slf4j
@BizFlowModule(value = BizFlowDeclarationEnum.LEND_APPLY_RESELECT_BANK_PREPARE)
public class BfLendApplyReselectBankPrepareModule extends AbstractLendApplyCommitBizFlowService {

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_FUND_ROTATION, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        LendApplyBo lendApplyBo = context.getLendApplyBo();
        LendApplyBo.BankRoute bankRoute = lendApplyBo.fetchBankRoute();
        log.info("资方重路由准备: bizSerial-{},bankInfo-{}", context.getInput().getBizSerial(), JSON.toJSONString(bankRoute));
        if (LeBizUtils.isDcp(lendApplyBo.fetchAccount().getAccountType())) {
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.DCP_RESELECT_BANK_INFO, Boolean.TRUE);
        }
        SelectBankUtils.updateRouteBankForReselectBankPrepare(bankRoute);
        return createSuccessProcessResult();
    }
}
