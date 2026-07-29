package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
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
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 还款金额再次校验
 * @author: wuqingwu
 * @create: 2024/04/24 15:28
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160020)
public class RepayApplyBizFlowPH160020ServiceImpl extends AbstractRepayBizFlowServiceImpl {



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
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160020;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();

        List<BaseRepaymentBill> repaymentBillList = RepaymentBillUtils.getRepaymentBillListByBaseNo(repayApplyBo.getCurrentRepaymentBaseBillNo(), repayApplyBo.getRepaymentBillList());
        //相同还款单元数据的还款单数量，只有按照还款模式策略拆还款单后，才会出现大于1的场景。
        //只有大于1，也就是按照还款模式拆分后生成的还款单才需要进试算金额校验。
        if(CollectionUtils.isNotEmpty(repaymentBillList) && repaymentBillList.size() == 1){
            return createSuccessProcessResult();
        }
        //当前还款单
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        //构建试算对象
        RepayTrialBoV3 repayTrialBo = initRepayTrialBoV3(repayApplyBo, repaymentBill, repaymentBill.getStageOrderItemList());
        //执行试算
        repayTrialPerformer.repayTrial4Stage(repayTrialBo);
        //金额校验
        if(repayTrialBo.getRepayRespAmount() == null || repayTrialBo.getRepayRespAmount() != repaymentBill.getRepayAmount()){
            log.warn(String.format("扣款前校验试算金额异常,试算金额:%s,还款单金额:%s",repayTrialBo.getRepayRespAmount(),repaymentBill.getRepayAmount()));
            return createPausedProcessResult("扣款前校验试算金额异常,等待重试");
        }
        return createSuccessProcessResult();
    }


    private RepayTrialBoV3 initRepayTrialBoV3(RepayApplyBo repayApplyBo,BaseRepaymentBill repaymentBill,List<StageOrderItem> stageOrderItemList) {
        RepayTrialBoV3 repayTrialBo = RepayTrialBoV3.builder()
                .uid(repayApplyBo.getUid())
                .bizSerial(repaymentBill.getRepaymentBillNo())
                .repayDate(repayApplyBo.getRepayApplyDate())
                .repayReqAmount(repaymentBill.getRepayAmount())
                .build();
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        stageOrderItemList.forEach(orderItem -> {
            stageOrderWrapperList.add(StageOrderWrapper.builder()
                    .stageOrderNo(orderItem.getStageOrderNo())
                    .uid(repayApplyBo.getUid())
                    .planInfoList(orderItem.getStagePlanItemList().stream().map(this::buildPlanInfo).collect(Collectors.toList()))
                    .build());
        });

        repayTrialBo.setStageOrderWrapperList(stageOrderWrapperList);
        Map<String,String> extMap = Maps.newHashMap();
        extMap.put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
        repayTrialBo.setExtraMap(extMap);
        return repayTrialBo;
    }

    private OrdersInfo.PlanInfo buildPlanInfo(StagePlanItem stagePlanItem) {
        return OrdersInfo.PlanInfo.builder().stagePlanNo(stagePlanItem.getStagePlanNo()).stageNo((int) stagePlanItem.getStageNo()).build();
    }

}
