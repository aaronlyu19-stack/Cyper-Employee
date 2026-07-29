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
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 苏宁银行-放款审批查询
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_BEFORE_PERSONALIZATION)
public class FundStandardOutSnLendApproveQueryProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Resource
    private BfFlowService bfFlowService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_APPROVE_QUERY, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> context, LendTransBo lendTransBo) {
        String bank = lendTransBo.getBank();
        LendForm lendForm = lendTransBo.getLendForm();
        QuotaHandleResult response = redisSerivce.getResultByCache(lendForm.getBank(), BizSupportEnum.LEND_APPROVAL_NOTIFY, lendForm.getBizSerial(), QuotaHandleResult.class);
        if (response == null){
            response = fundGatewayAdaptor.sendMsg(bank, TransCodeEnum.LEND_APPROVE_QUERY, JSONObject.toJSONString(lendTransBo), QuotaHandleResult.class);
        }
        log.warn("苏宁银行放款查询, {}, {}", lendTransBo.getBizSerial(), JSONObject.toJSONString(response));

        if (response == null || response.getStatus() == StatusEnum.PROCESS){
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
            return createPausedProcessResult("苏宁放款审批查询未返回终态");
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

        if (response.getStatus() == StatusEnum.SUCCESS) {
            context.addFact(DecisionInputConstant.FUNDSTANDARD_LEND_PERSONALIZED_STATUS, StatusEnum.SUCCESS);
            context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }

        if (response.getStatus() == StatusEnum.NOT_EXIST) {
            // NOT_EXIST判断
            boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(lendForm.getBizSerial(), getName(), context.getFacts(), null);
            if (isOverTimeLimit) {
                // 超时处理为失败
                log.info("苏宁放款审批查询多次查询仍未查询到，NOT_EXIST超时设置为失败,bizSerial={}", lendForm.getBizSerial());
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
        }

        context.addFact(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.PROCESS);
        return createPausedProcessResult("苏宁放款审批查询未返回终态");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
