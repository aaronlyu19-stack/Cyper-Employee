package cn.caijiajia.fundcore.service.pipeline.lend.snbank;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.SnContractQueryResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant.CONTRACT_INFO;


/**
 * 苏宁银行-牵头行协议查询
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutSnContractQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ConfigurationService configurationService;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.QUERY_AGREEMENT, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();

        Integer handledTimes = context.getBizKey().startsWith("PF") ? bfFlowService.getExecutionHandledTimes(getName(), context.getFacts()) : context.getProcessInfo().getHandledTimes();

        //资金配置中心利率
        String costOfCapital = configurationService.getInterestRate(lendTransBo.getBank(), lendTransBo.getAssetId());
        lendTransBo.getDataJson().put(GwParamKeyConstant.COST_OF_CAPITAL, costOfCapital);
        lendTransBo.getDataJson().put(GwParamKeyConstant.BIZ_FLOW_HANDLER_TIMES, handledTimes);

        SnContractQueryResult result = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.QUERY_AGREEMENT,
                JSONObject.toJSONString(lendTransBo), SnContractQueryResult.class);
        lendTransBo.getDataJson().put(CONTRACT_INFO, result);
        if (result != null && StatusEnum.SUCCESS == result.getStatus()){
            return createSuccessProcessResult();
        } else if (result != null && StatusEnum.FAIL.equals(result.getStatus())) {
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.FAIL);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL);
            QuotaHandleResult lendResult = QuotaHandleResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(result.getRetMsg())
                    .retCode(result.getRetCode())
                    .build();
            lendTransBo.getLendProcess().setLendResult(lendResult);
            return createSuccessProcessResult();
        } else {
            log.warn("苏宁放款申请前协议查询失败, {}", JSONObject.toJSONString(result));
            return createPausedProcessResult("苏宁银行放款申请前协议查询失败");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
