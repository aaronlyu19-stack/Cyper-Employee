package cn.caijiajia.lendengine.lendapply.bizflow.process.commit.agreementcreation;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.contract.common.constant.ScenePeriodsEnum;
import cn.caijiajia.contract.sdk.dto.ContractTransResult;
import cn.caijiajia.contract.sdk.service.ContractTransService;
import cn.caijiajia.flowtrace.annotation.ContextBizDataType;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.flowtrace.annotation.FlowNodeBizData;
import cn.caijiajia.lendengine.common.constant.LendEngineServiceMapConstant;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowDeclarationEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.constants.BizFlowFactEnum;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.AbstractLendApplyCommitBizFlowService;
import cn.caijiajia.lendengine.lendapply.bizflow.definition.BizFlowModule;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyCommitContext;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import cn.caijiajia.lendengine.lendapply.bizflow.util.BizFlowContextUtils;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.esign.IEsignService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 产品授信协议结果处理
 *
 * @author fuxiaofei
 * at 2023/9/13 10:18 上午
 */
@Slf4j
@BizFlowModule(name = BizFlowDeclarationEnum.LEND_APPLY_PRODUCT_CREDIT_CONTRACT_RESULT)
public class BfLendApplyProductCreditContractResultModule extends AbstractLendApplyCommitBizFlowService {

    @Autowired
    private IEsignService esignService;

    @Autowired
    private BfLendApplyProductCreditContractCreationModule bfLendApplyProductCreditContractCreationModule;

    @Autowired
    private ContractTransService contractTransService;

    @Override
    @FlowNode(nodeId = LendEngineServiceMapConstant.LENDENGINE_LOAN_AUDIT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendApplyCommitContext> processContext, @FlowNodeBizData(type = ContextBizDataType.PROXY) LendApplyCommitContext context) {
        if (!BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.PRODUCT_CONTRACT_CREATE_BLOCK).orElse(false)) {
            return createSuccessProcessResult();
        }
        if (blockContractCreate(processContext)) {
            // 熔断并重试时进行补偿
            if (BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.PRODUCT_CONTRACT_CREATE_SUBMIT_FUSE).orElse(false)
                    && BizFlowContextUtils.getFactBoolean(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY).orElse(false)) {
                boolean b = bfLendApplyProductCreditContractCreationModule.doContractCreate(processContext, false);
                if (!b) {
                    return createSuccessProcessResult();
                }
                BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.PRODUCT_CONTRACT_CREATE_SUBMIT_FUSE);
            }
            BizFlowContextUtils.addFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY, Boolean.TRUE);
            return createPausedProcessResult("协议阻塞生成中");
        }
        BizFlowContextUtils.removeFact(processContext, BizFlowFactEnum.BIZ_FLOW_NODE_RETRY);
        return createSuccessProcessResult();
    }

    /**
     * 判断协议生成是否阻塞（即是否有协议还在生成中）
     *
     * @param processContext 上下文
     * @return true:有协议生成中 false:
     */
    public boolean blockContractCreate(ProcessContext<LendApplyCommitContext> processContext) {
        LendApplyCommitInput input = processContext.getRequestParam().getInput();
        final String uid = input.getUid();
        try {
            // 调用 SDK 查询协议生成结果
            final ContractTransResult contractTransResult = contractTransService.fetchContractResult(input.getUid(), input.getBizSerial(), null,
                    ScenePeriodsEnum.CREDIT_PRODUCT.name());
            // 返回阻塞结果
            return contractTransResult.getBlocked();
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("协议生成V2结果查询失败", input.getBizSerial(), uid));
            return true;
        }
    }

}
