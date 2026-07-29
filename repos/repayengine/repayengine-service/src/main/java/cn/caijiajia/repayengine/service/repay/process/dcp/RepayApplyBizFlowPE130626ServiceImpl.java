package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderContext;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.strategy.RepayStrategyInputPlanBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 还款模式策略入参
 * @author: wuqingwu
 * @create: 2024/04/01 20:29
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130626)
public class RepayApplyBizFlowPE130626ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private FundConfig fundConfig;
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE130626;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        RepayApplyContext repayApplyContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayApplyContext.getBo();
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyBaseRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());
        RepayTrialPlanListComponent repayTrialPlanListComponent = repaymentBillHandleForDcp.getRepayTrialPlanListComponent();
        Map<String, Object> routeFacts = Maps.newHashMap();

        routeFacts.put(RouteFactConstants.UID, repayApplyContext.getUid());
        routeFacts.put(RouteFactConstants.ASSET_BANK, repayTrialPlanListComponent.getAssetBank().name());
        routeFacts.put(RouteFactConstants.ASSET_ID, repayTrialPlanListComponent.getAssetId());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(repayTrialPlanListComponent.getAssetBank().name() + Constant.MIDDLE_LINE_SPLIT_CHAR + repayTrialPlanListComponent.getAssetId()));
        routeFacts.put(RouteFactConstants.STRATEGY_PARAM_REPAY_WAY, repayApplyBo.getRepayWay().name());
        routeFacts.put(RouteFactConstants.STRATEGY_PARAM_PAY_TYPE, repayApplyContext.getReq().getPayToolList().get(0).getPayType().name());
        routeFacts.put(RouteFactConstants.STRATEGY_PARAM_PLAN_LIST, buildPlanInfoList(repayTrialPlanListComponent,repayApplyContext.getStageOrderContextMap()));
        processContext.addFacts(routeFacts);

    }

    /**
     * 构建还款模式策略入参，分期信息列表
     * @param repayTrialPlanListComponent
     * @param stageOrderContextMap
     * @return
     */
    private List<RepayStrategyInputPlanBo> buildPlanInfoList(RepayTrialPlanListComponent repayTrialPlanListComponent, Map<String, StageOrderContext> stageOrderContextMap) {
        Map<String, Boolean> stagePlanFundPayOffMap = stageOrderContextMap.values().stream()
                .map(StageOrderContext::fetchStagePlanContextList)
                .flatMap(Collection::stream)
                .filter(item -> item.getFundPayOff() != null)
                .collect(Collectors.toMap(StageOrderContext.StagePlanContext::getStagePlanNo, StageOrderContext.StagePlanContext::getFundPayOff));
        List<RepayStrategyInputPlanBo> repayStrategyInputPlanBoList = Lists.newArrayList();
        repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().forEach(item -> {
            repayStrategyInputPlanBoList.add(RepayStrategyInputPlanBo.builder().planNo(item.getStagePlanNo())
            .repayScene(item.getRepayScene())
            .fundPayOff(BooleanUtils.isTrue(stagePlanFundPayOffMap.get(item.getStagePlanNo())))
            .build());
        });
        return repayStrategyInputPlanBoList;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
