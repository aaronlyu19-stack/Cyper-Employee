package cn.caijiajia.fundcore.service.pipeline.v2.repay.htbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.yuecai.BizFlowConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
public class HtbankRepayProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;
    @Autowired
    private IRepayService repayService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private RedisSerivce redisSerivce;


    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        //流水号
        try {

            String pausedKey = redisSerivce.setBizFlowPausedTime(repayTransBo.getRepayPausedRedisKey(), repayTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.REPAY.name());
            repayTransBo.setRepayPausedRedisKey(pausedKey);

            String repayNo = sequenceUtil.getSeqNo(repayTransBo.getBank(), BizSupportEnum.REPAY);
            String bank = repayTransBo.getBank();
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());
            List<Integer> integerList = repayTransBo.getStageNoList();
            if (org.springframework.util.CollectionUtils.isEmpty(integerList)) {
                integerList = repayTransBo.getStageNoList();
            }
            List<StagePlan> stagePlans = stagePlanService.selectEarltSettlePlans(repayTransBo.getOrderNo(),
                    Collections.min(integerList), Collections.max(integerList));

            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            String repayType = null;
            StagePlan firstStagePlan = stagePlans.get(0);
            if (firstStagePlan.getIsMargin() != null && firstStagePlan.getIsMargin()) {
                //代偿标志
                repayType = "03";

            } else if (DateUtils.compareDate(DateUtils.addDay(firstStagePlan.getRepayDate(),
                    configs.getFundcoreRepayGracePeriod().get(bank)), firstStagePlan.getHbRepaidTime()) < 0) {
                //逾期标志
                repayType = "04";
            } else if ((stagePlans.stream().filter(stagePlan -> stagePlan.getStageNo().equals(stagePlan.getTotalStage())).count() > 0 && stagePlans.size() > 1)
                    || (firstStagePlan.getStageNo().equals(firstStagePlan.getTotalStage())
                    && DateUtils.compareDate(firstStagePlan.getHbRepaidTime(), firstStagePlan.getRepayDate()) < 0)) {
                //提前结清
                repayType = "01";
            } else if (stagePlans.size() == 1 && DateUtils.compareDate(DateUtils.addDay(firstStagePlan.getRepayDate(),
                    configs.getFundcoreRepayGracePeriod().get(bank)), firstStagePlan.getHbRepaidTime()) >= 0) {
                //期供还款
                repayType = "02";
            }
            Map<String, String> repayExtParam = Maps.newHashMap();
            repayExtParam.put("repayType", repayType);
            repayTransBo.setAmount(stagePlans.stream().map(StagePlan::getTotalAmount).reduce(Integer::sum).get());
            repayTransBo.setRepayApplyNo(repayNo);
            repayTransBo.setRepayExtParam(repayExtParam);
            repayTransBo.setStageNoList(stagePlans.stream().map(stagePlan -> stagePlan.getStageNo()).collect(Collectors.toList()));
            repayTransBo.setRequestNo(stageOrder.getTransSerial());
            repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
            repayTransBo.setOrderNo(stageOrder.getStageOrderNo());
            repayTransBo.setUid(stageOrder.getUid());
        } catch (Exception e) {
            log.warn("订单{}华通银行还款异常{}", repayTransBo.getOrderNo(), e);
            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.PROCESS);
            return ProcessResult.builder()
                    .processExecStatus(BizFlowStatus.PAUSED)
                    .build();
        }
        RepayResult repayResult = null;
        try {
            repayResult = repayService.repayApply(repayTransBo);
        } catch (Exception e) {
            log.warn("订单号{}执行{}调用网关异常{}", repayTransBo.getOrderNo(), this.getName(), e);
        } finally {
            log.info("订单号{}执行{}调用网关返回值{}", repayTransBo.getOrderNo(), this.getName(), JSONObject.toJSONString(repayResult));
            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.SUCCESS);
            return ProcessResult.builder().
                    processExecStatus(BizFlowStatus.SUCCESS).
                    build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    public List<Integer> getStageNoList(RepayTransBo repayTransBo, StageOrder stageOrder) {
        List<Integer> integerList = null;
        if (Collections.max(repayTransBo.getStageNoList()).equals(stageOrder.getTotalStage()) && stageOrder.getSettleUpAt() != null) {
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
            integerList = stagePlanList.stream().filter(stagePlan -> {
                return stagePlan.getHbRepaidTime() != null
                        && stagePlan.getHbRepaidTime().compareTo(stageOrder.getSettleUpAt()) == 0;
            }).map(StagePlan::getStageNo).collect(Collectors.toList());
        }
        return integerList;
    }

}
