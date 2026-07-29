package cn.caijiajia.fundcore.service.pipeline.lend.snbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 苏宁银行-放款审批
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutSnLendApproveApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private StageService stageService;


    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_APPROVE_APPLY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        String applyNo = lendTransBo.getLendProcess().getApplyNo();
        LendForm lendForm = lendTransBo.getLendForm();
        stageService.saveTransSerialByBizSerial(lendForm.getBizSerial(), applyNo);

        QuotaHandleResult response = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LEND_APPROVE_APPLY,
                JSONObject.toJSONString(lendTransBo), QuotaHandleResult.class);
        lendTransBo.getDataJson().put(GwParamKeyConstant.LEND_APPROVE_APPLY, response);

        if (response == null || response.getStatus() == StatusEnum.PROCESS){
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("苏宁放款审批请求未返回终态");
        }

        if (response.getStatus() == StatusEnum.FAIL){
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            QuotaHandleResult result = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(response.getRetMsg())
                    .retCode(response.getRetCode())
                    .build();
            lendTransBo.getLendProcess().setLendResult(result);
            return createSuccessProcessResult();
        }

        context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
