package cn.caijiajia.fundcore.service.pipeline.v2.repay.aibank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum.PAY_OFF;

/**
 * 百信还款检查process
 * @Author wangjingyuan
 * @Date 2019-06-05 10:23
 * @Version 1.0
 **/
@Slf4j
@Service
public class AibankRepayCheckProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 百信还款前置检查Process
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {

        // 还款检查输入项设置初始值
        processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);

        String orderNo = repayTransBo.getRepayReq().getOrderNo();
        StageOrder stageOrderInfo = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(orderNo);

        // 当前订单的所有分期计划的hb_status是否等于payoff
        boolean allStagePlanIsPayOff = stagePlans.stream().allMatch(stagePlan -> stagePlan.getHbStatus().equals(PAY_OFF.name()));
        // 订单表的hb_status是否等于payoff
        boolean stageOrderIsPayOff = PAY_OFF.name().equals(stageOrderInfo.getHbStatus()) ;

        if (repayTransBo.getStageNoList().size() > 1 || isLastStageNo(repayTransBo,orderNo) || allStagePlanIsPayOff || stageOrderIsPayOff) {
            log.info("开始推送提前结清还款信息流");
            setRepayExtParam(repayTransBo,true);
            return createSuccessProcessResult();

        } else {

            // 当前分期之前的分期是否都已经与资方结清
            List<StagePlan> currentStageBefore = stagePlans.stream()
                    .filter(stagePlan -> stagePlan.getStageNo().compareTo(repayTransBo.getStageNoList().get(0)) < 0)
                    .collect(Collectors.toList());
            boolean currentStageBeforeIsSettle;
            if (CollectionUtils.isEmpty(currentStageBefore)) {
                // 首期还款
                currentStageBeforeIsSettle = true;
            } else {
                // 非首期还款，需要校验历史分期是否已经都和资方结清
                currentStageBeforeIsSettle = currentStageBefore.stream().allMatch(stagePlan -> stagePlan.getFundStatus().equals(PAY_OFF.toString()));
            }

            if (currentStageBeforeIsSettle) {
                log.info("开始推送正常还款或者逾期还款的信息流");
                setRepayExtParam(repayTransBo,false);
                return createSuccessProcessResult();
            }

            return createPausedProcessResult("有历史分期未与资方结清");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    /**
     * 设置扩展参数
     * @param repayTransBo
     */
    private void setRepayExtParam(RepayTransBo repayTransBo,boolean isSettleAdvance) {
        Map<String, String> repayExtParam = Maps.newHashMap();
        if(isSettleAdvance){
            repayExtParam.put("settleFlat", "1");
        }else {
            repayExtParam.put("settleFlat", "0");
        }
        repayTransBo.setRepayExtParam(repayExtParam);
    }

    /**
     * 当前还款分期是否为最后一期
     * @param repayTransBo
     * @param orderNo
     * @return
     */
    private boolean isLastStageNo(RepayTransBo repayTransBo,String orderNo){
        int size = repayTransBo.getStageNoList().size();
        Integer currentStageNo = repayTransBo.getStageNoList().get(size - 1);
        StagePlan  currentStagePlan = stagePlanService.getStagePlan(orderNo,currentStageNo);
        return currentStageNo.equals(currentStagePlan.getTotalStage());
    }

}