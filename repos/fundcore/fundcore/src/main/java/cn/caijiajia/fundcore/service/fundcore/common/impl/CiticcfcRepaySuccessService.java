package cn.caijiajia.fundcore.service.fundcore.common.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RepayLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.citiccfc.zsph.CiticcfcZsphRepaySuccessService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.constant.AssetIdConstant.AssetIdMap;

/**
 * Created by huangshimin on 2019-08-06.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.CITICCFC)
public class CiticcfcRepaySuccessService extends RepayLogService {


    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private CiticcfcZsphRepaySuccessService citiccfcZsphRepaySuccessService;
    @Autowired
    private Configs configs;

    @Autowired
    private ApplicationContext applicationContext;


    @Override
    public void updateStagePlanFundStatus(RepayResult result, RepayTransBo repayTransBo) {
        // 新资产包更新规则
        if (AssetIdMap.containsKey(repayTransBo.getAssetId())) {
            citiccfcZsphRepaySuccessService.updateStagePlanFundStatus(result, repayTransBo);
        } else {
            updateSettlePlans(result, repayTransBo, AssetIdMap.containsKey(repayTransBo.getAssetId()));
        }
    }

    private void updateSettlePlans(RepayResult result, RepayTransBo repayTransBo, boolean updateHbStatus) {
        String orderNo = Optional.ofNullable(result.getOrderNo()).orElseGet(() -> repayTransBo.getRepayReq().getOrderNo());
        //防止上下文里的期次有的已经发生了还款，导致实扣金额不正确，重新获取资方状态是lending的订单
        List<StagePlan> plans = stagePlanService.getStagePlanByStageOrderNo(orderNo);
        List<StagePlan> stagePlanList = plans.stream().filter(stagePlan -> {
            Integer compensateDays = configs.getFundcoreRepayGracePeriod().get(repayTransBo.getBank());
            compensateDays = compensateDays + 1;
            Date repayDate = stagePlan.getRepayDate();
            Date marginEndDate = new DateTime(repayDate).plusDays(compensateDays).toDate();
            if (StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()) && DateUtils.compareDate(new Date(), marginEndDate) != 0) {
                return true;
            }
            return false;
        }).collect(Collectors.toList());
        List<Integer> planNos = Lists.transform(stagePlanList, StagePlan::getStageNo);
        RepayResult repayResult = repayTransBo.getRepayResult();
        Date repayTime = Optional.ofNullable(result.getRepayTime()).orElseGet(() -> new Date());
        repayResult.setRepayTime(repayTime);
        stagePlanList.forEach(plan -> {
            BigDecimal interest = repayTransBo.getRepayTrialResp().getInterest();
            StagePlan updatePlan = new StagePlan();
            if (plan.getStageNo().equals(Collections.min(planNos))) {
                updatePlan.setId(plan.getId());
                updatePlan.setActualAmount(plan.getPrincipal() + interest.intValue());
            } else {
                updatePlan.setId(plan.getId());
                updatePlan.setActualAmount(plan.getPrincipal());
            }
            if (updateHbStatus) {
                updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                updatePlan.setHbRepaidTime(repayTime);
            }
            updatePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updatePlan.setFundRepaidTime(repayTime);
            stagePlanService.updateStagePlanSelective(updatePlan);
        });
        // 如果还款计划全部结清，则订单结清
        Integer maxStageNo = planNos.stream().max(Integer::compareTo).get();
        if (maxStageNo.equals(repayTransBo.getRepayReq().getStagePlans().get(0).getTotalStage())) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setSettleUpAt(repayTime);
            if (updateHbStatus) {
                updateOrder.setHbStatus(TransResultStatus.SUCCESS.toString());
            }
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setFundRepayTime(repayTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }

        if (repayResult != null && repayResult.getStatus() == StatusEnum.SUCCESS) {
            TransLog updateLog = new TransLog();
            Optional.ofNullable(repayTransBo.getRepayTrialResp().getTrialAmount())
                    .ifPresent(amt -> {
                        if (!updateHbStatus) {
                            updateLog.setAmount(amt.intValue());
                        }
                    });
            if (updateHbStatus) {
                updateLog.setResult(TransResultStatus.SUCCESS.toString());
            }
            // 记录扣款结果
            updateLog.setRespInfo(JSONObject.toJSONString(repayResult));
            transLogService.updateTransLogByBizSerial(updateLog, repayTransBo.getBizSerial());
        }

//        int totalPrincipal = stagePlanList.stream().mapToInt(StagePlan::getPrincipal).sum();
//        CreditAvailableLimitBo creditAvailableLimitBo = new CreditAvailableLimitBo();
//        creditAvailableLimitBo.setUid(repayTransBo.getUid());
//        creditAvailableLimitBo.setCreditOperateType(CreditOperateType.CREDIT_RECOVERY);
//        creditAvailableLimitBo.setAmount(new BigDecimal(String.valueOf(totalPrincipal)));
//        log.info("bank:{},发送可用额度变更事件：{}",repayTransBo.getBank(), JSONObject.toJSONString(creditAvailableLimitBo));
//        applicationContext.publishEvent(new CreditAvailableLimitEvent<>(repayTransBo.getBank(),creditAvailableLimitBo));
    }

    @Override
    public String getBank() {
        return BankEnum.CITICCFC.toString();
    }


}
