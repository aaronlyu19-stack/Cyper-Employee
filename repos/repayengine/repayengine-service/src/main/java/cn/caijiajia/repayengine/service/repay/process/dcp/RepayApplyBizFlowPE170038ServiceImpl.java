package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.dcp.service.DcpLoanCoreService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.util.RELog;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @description: 更新订单信息
 * @author: wuqingwu
 * @create: 2024/04/12 13:43
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170038)
public class RepayApplyBizFlowPE170038ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private DcpLoanCoreService dcpLoanCoreService;


    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }
    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170038;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "入账后处理准备「PE170038」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        List<RepayTrialPlanListComponent> repayTrialPlanListComponentList = repayApplyBo.getRepaymentBillHandleForDcpList().stream()
                .map(RepaymentBillHandleForDcp::fetchUnmergeRepayTrialPlanListComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        List<StageOrderWrapper> stageOrderWrapperList = dcpLoanCoreService.queryStageOrderWrapperList(repayApplyBo.getUid(), repayTrialPlanListComponentList, null);

        Map<String, StageOrderWrapper> stageOrderWrapperMapByStageOrderNo = stageOrderWrapperList.stream().collect(Collectors.toMap(StageOrderWrapper::getStageOrderNo, Function.identity()));
        Map<String, StageOrderWrapper.StagePlan> stagePlanMapByStagePlanNo = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .collect(Collectors.toMap(StageOrderWrapper.StagePlan::getStagePlanNo, Function.identity()));
        List<StagePlanItem> stagePlanItemList = repayTrialPlanListComponentList.stream()
                .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .map(stagePlanRepayComponent -> buildStagePlanItem(stageOrderWrapperMapByStageOrderNo.get(stagePlanRepayComponent.getStageOrderNo()), stagePlanMapByStagePlanNo.get(stagePlanRepayComponent.getStagePlanNo()))
                ).collect(Collectors.toList());

        // 重新生成StagePlanItem兼容后续业务逻辑，重新获取最新的StageOrderWrapper
        repayApplyBo.setStagePlanItemList(stagePlanItemList);
        repayContext.setStageOrderWrapperList(stageOrderWrapperList);
    }

    private StagePlanItem buildStagePlanItem(StageOrderWrapper stageOrderWrapper, StageOrderWrapper.StagePlan stagePlanItem) {
        return StagePlanItem.builder()
                .stageOrderNo(stageOrderWrapper.getStageOrderNo())
                .stagePlanNo(stagePlanItem.getStagePlanNo())
                .stageNo(stagePlanItem.getStageNo().shortValue())
                .assetBank(stageOrderWrapper.getBank())
                .assetId(stageOrderWrapper.getAssetId())
                .billStatus(stageOrderWrapper.getBillStatus())
                .billCycle(stagePlanItem.getBillCycle())
                .orderStatus(stageOrderWrapper.getOrderStatus())
                .lendStatus(stagePlanItem.getLendStatus())
                .exceedStatus(stagePlanItem.getExceedStatus())
                .businessType(stageOrderWrapper.getBusinessType())
                .product(stageOrderWrapper.getProduct())
                .channel(stageOrderWrapper.getChannel())
                .firstInterestDate(stageOrderWrapper.getFirstInterestDate())
                .repaymentDate(stagePlanItem.getRepaymentDate())
                .build();
    }
}
