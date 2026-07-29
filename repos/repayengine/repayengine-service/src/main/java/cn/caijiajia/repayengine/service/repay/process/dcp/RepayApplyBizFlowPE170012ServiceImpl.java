package cn.caijiajia.repayengine.service.repay.process.dcp;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepayTrialPlanListComponent;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.repay.RepayTrialBoV3;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.trial.IRepayTrialPerformer;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 还款金额再次校验
 * @author: wuqingwu
 * @create: 2024/04/15 18:18
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170012)
public class RepayApplyBizFlowPE170012ServiceImpl extends AbstractRepayBizFlowServiceImpl {



    @Autowired
    private IRepayTrialPerformer repayTrialPerformer;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PE170012;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        RepaymentBillHandleForDcp repaymentBillHandleForDcp = RepaymentBillUtils.safetyRepaymentBillHandle(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillHandleForDcpList());
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
//相同还款单元数据的还款单数量，只有按照还款模式策略拆还款单后，才会出现大于1的场景。
        long sameRepaymentBaseNoNum = repayApplyBo.getRepaymentBillHandleForDcpList().stream().filter(item -> item.getRepaymentBillBaseNo().equals(repaymentBillHandleForDcp.getRepaymentBillBaseNo()))
                .count();

        //只有大于1，也就是按照还款模式拆分后生成的还款单才需要进试算金额校验。
        if(sameRepaymentBaseNoNum == 1){
            return createSuccessProcessResult();
        }

        RepayTrialBoV3 repayTrialBo = initRepayTrialBoV3(repayApplyBo, repaymentBill, repaymentBillHandleForDcp);

        repayTrialPerformer.repayTrial4Bill(repayTrialBo);

        if(repayTrialBo.getRepayRespAmount() == null || repayTrialBo.getRepayRespAmount() != repaymentBill.getRepayAmount()){
            log.warn(String.format("扣款前校验试算金额异常,试算金额:%s,还款单金额:%s",repayTrialBo.getRepayRespAmount(),repaymentBill.getRepayAmount()));
            return createPausedProcessResult("扣款前校验试算金额异常,等待重试");
        }
        return createSuccessProcessResult();
    }


    private RepayTrialBoV3 initRepayTrialBoV3(RepayApplyBo repayApplyBo,BaseRepaymentBill repaymentBill,RepaymentBillHandleForDcp repaymentBillHandleForDcp) {
        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayApplyBo.getUid())
                .bizSerial(repaymentBill.getRepaymentBillNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .repayReqAmount(repaymentBill.getRepayAmount())
                .build();

        Map<String,RepayTrialPlanListComponent> componentMap = Maps.newHashMap();
        List<RepayTrialPlanListComponent> planListComponentList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList();
        for (RepayTrialPlanListComponent repayTrialPlanListComponent : planListComponentList){
            Map<String, List<StagePlanRepayComponent>> planInfoMap = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));
            planInfoMap.forEach((orderNo,list) -> {
                componentMap.putIfAbsent(orderNo,repayTrialPlanListComponent);
            });
        }

        Map<String, List<StagePlanRepayComponent>> planInfoByorderNoMap = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList().stream()
                .map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));

        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        planInfoByorderNoMap.forEach((orderNo,planInfoList) -> {
            stageOrderWrapperList.add(StageOrderWrapper.builder()
                    .stageOrderNo(orderNo)
                    .uid(repayApplyBo.getUid())
                    .bank(componentMap.get(orderNo).getAssetBank())
                    .assetId(componentMap.get(orderNo).getAssetId())
                    .fundTag(componentMap.get(orderNo).getFundTag())
                    .planInfoList(planInfoList.stream().map(this::buildPlanInfo).collect(Collectors.toList()))
                    .build());

        });
        //账期号
        List<String> billNoList = repaymentBillHandleForDcp.fetchUnmergeRepayTrialPlanListComponentList().stream().map(RepayTrialPlanListComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream).map(StagePlanRepayComponent::getBillNo).distinct().collect(Collectors.toList());

        repayTrialBo.setStageOrderWrapperList(stageOrderWrapperList);
        repayTrialBo.setBillNoList(billNoList);
        Map<String,String> extMap = Maps.newHashMap();
        extMap.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
        repayTrialBo.setExtraMap(extMap);
        return repayTrialBo;
    }

    private OrdersInfo.PlanInfo buildPlanInfo(StagePlanRepayComponent component) {
        return OrdersInfo.PlanInfo.builder().stagePlanNo(component.getStagePlanNo()).stageNo(component.getStageNo()).build();
    }
}
