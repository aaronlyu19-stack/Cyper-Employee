package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ComponentInfoEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepayTotalComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayTotalComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByAmountRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.route.RepayChannelStrategyResp;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.bo.RepayEngineLocalRepayChannelDecisionConfig;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillComposeStorage;
import cn.caijiajia.repayengine.service.deduct.dto.DeductBillDefinition;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillBuilder;
import cn.caijiajia.repayengine.service.handler.BaseDeductBillHandler;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import cn.caijiajia.repayengine.service.middleware.validator.RepayPropertyValidator;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.RepayChannelStrategyRespParser;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/05/11 15:39
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030920S1)
public class RepayApplyBizFlowPE030920S1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepayPropertyValidator validator;
    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE030920S1;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "根据扣款拆单决策完成扣款单「PE030920」异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        Map<String, RepaymentBillHandleForDcp> map = repayApplyBo.getRepaymentBillHandleForDcpList().stream().collect(Collectors.toMap(RepaymentBillHandleForDcp::getRepaymentBillNo, Function.identity()));
        ByAmountRepaymentBill repaymentBill= (ByAmountRepaymentBill) RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());

        RepaymentBillHandleForDcp repaymentBillHandleForDcp = map.get(repaymentBill.getRepaymentBillNo());
        Iterator<BaseDeductBill> deductBillIterator = repaymentBill.getDeductBillList().iterator();
        List<BaseDeductBill> deductBillListPostDecisionTotal = Lists.newArrayList();
        while (deductBillIterator.hasNext()) {
            BaseDeductBill deductBill = deductBillIterator.next();
            if (!decisionRepayChannelForDeductBill(deductBill)) {
                continue;
            }
            deductBillIterator.remove();
            List<BaseDeductBill> deductBillListPostDecision = decisionByLocalRepayChannelStrategy(repaymentBill.getRepayChannelStrategyResp(), repaymentBillHandleForDcp, deductBill);
            deductBillListPostDecisionTotal.addAll(deductBillListPostDecision);
        }
        repaymentBill.getDeductBillList().addAll(deductBillListPostDecisionTotal);
    }


    private boolean decisionRepayChannelForDeductBill(BaseDeductBill deductBill) {
        return deductBill.getPayType() == PayType.DEBIT_CARD || deductBill.getPayType() == PayType.ALIPAY_SDK || deductBill.getPayType() == PayType.ALIPAY_API;
    }

    private List<BaseDeductBill> decisionByLocalRepayChannelStrategy(RepayChannelStrategyResp strategyResp, RepaymentBillHandleForDcp repaymentBillHandleForDcp, BaseDeductBill deductBill) {
        List<DeductBillDefinition> deductBillDefinitionList = resolveBillDefinitionList(strategyResp, deductBill.getPayType());
        DeductBillComposeStorage storage = simpleBuildDeductBillComposeStorageList(deductBillDefinitionList, repaymentBillHandleForDcp);
        return Lists.newArrayList(DeductBillBuilder.assembleDcpDeductBillComposeStorage(storage, deductBill));
    }


    /**
     * 根据决策结果，还款试算结果，支付工具等，构建「DeductBill 元数据定义」
     */
    private List<DeductBillDefinition> resolveBillDefinitionList(RepayChannelStrategyResp repayChannelStrategyResp, PayType payType) {
        List<DeductBillDefinition> deductBillDefinitionList;
        if (payType == PayType.AO_OFFLINE_PAY || payType == PayType.WECHAT_PAY) {
            deductBillDefinitionList = RepayChannelStrategyRespParser.buildMergedDeductBillDefinition();
        } else {
            if(repayChannelStrategyResp == null){
                deductBillDefinitionList = RepayChannelStrategyRespParser.buildDeductBillDefinitionForSystemChannel();
            } else{
                deductBillDefinitionList = RepayChannelStrategyRespParser.resolveDeductBillDefinitionList(repayChannelStrategyResp);
            }
        }
        deductBillDefinitionList.forEach(validator::validate);
        return deductBillDefinitionList;
    }

    private DeductBillComposeStorage simpleBuildDeductBillComposeStorageList(List<DeductBillDefinition> deductBillDefinitionList, RepaymentBillHandleForDcp repaymentBillHandleForDcp) {
        if (CollectionUtils.size(deductBillDefinitionList) != 1) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.DEDUCT_STRATEGY_RESULT_DEAL_ERROR.getMsg(), deductBillDefinitionList));
            throw REExceptionUtils.newClientException(ErrorCode.DEDUCT_STRATEGY_RESULT_DEAL_ERROR);
        }
        return buildDeductBillComposeStorage(deductBillDefinitionList.get(0), repaymentBillHandleForDcp.getRepayTrialPlanListComponent());
    }

    private DeductBillComposeStorage buildDeductBillComposeStorage(DeductBillDefinition deductBillDefinition, RepayTrialPlanListComponent repayTrialPlanListComponent) {
        DeductBillComposeStorage storage = new DeductBillComposeStorage();
        storage.setDeductBillDefinition(deductBillDefinition);
        storage.setStagePlanRepayComponentMap(buildComponentMap(repayTrialPlanListComponent.getStagePlanRepayComponentList()));
        return storage;
    }

    private Map<String, StagePlanRepayTotalComponent> buildComponentMap(List<StagePlanRepayComponent> stagePlanRepayComponentList) {
        List<StagePlanRepayTotalComponent> stagePlanRepayTotalComponentList = Lists.newArrayList();
        stagePlanRepayComponentList.forEach(stagePlanRepayComponent ->{
            stagePlanRepayTotalComponentList.add(StagePlanRepayTotalComponent.builder()
                    .billNo(stagePlanRepayComponent.getBillNo())
                    .stageNo(stagePlanRepayComponent.getStageNo())
                    .stageOrderNo(stagePlanRepayComponent.getStageOrderNo())
                    .stagePlanNo(stagePlanRepayComponent.getStagePlanNo())
                    .repayComponentInfoList(buildRepayComponentInfo(stagePlanRepayComponent.getRepayComponentInfoList()))
                    .build());
        });
        return stagePlanRepayTotalComponentList.stream()
                .collect(Collectors.toMap(StagePlanRepayTotalComponent::getStagePlanNo, Function.identity()));
    }

    private List<RepayTotalComponentInfo> buildRepayComponentInfo(List<RepayComponentInfo> repayComponentInfoList) {
        List<RepayTotalComponentInfo> repayTotalComponentInfoList = Lists.newArrayList();
        repayComponentInfoList.forEach(repayComponentInfo -> {
            repayTotalComponentInfoList.add(RepayTotalComponentInfo.builder()
                    .repayAmount(repayComponentInfo.getRepayAmount())
                    .componentsEnum(ComponentInfoEnum.valueOf(repayComponentInfo.getComponentsEnum().name()))
                    .build());
        });
        return repayTotalComponentInfoList;
    }
}
