package cn.caijiajia.fundcore.service.fundcore.reconciliation;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.bo.clearing.*;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Slf4j
@Service
public class JrFundRepayPlanService extends LightFundStagePlanService{

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private ClearingSyncPlanService clearingSyncPlanService;
    // 授信申请流水｜借据号｜订单状态｜当前期次｜当前分期状态｜应还日期｜实际还款日期｜逾期天数｜
    // 应还总金额｜应还本金｜应还利息｜应还手续费｜应还服务费｜应还罚息｜应还保费/担保费｜应还滞纳金｜应还提现手续费｜
    // 未还总金额｜未还本金｜未还利息｜未还手续费｜未还服务费｜未还罚息｜未还保费/担保费｜未还滞纳金｜未还提现手续费｜
    // 已还总金额｜已还本金｜已还利息｜已还手续费｜已还服务费｜已还罚息｜已还保费/担保费｜已还滞纳金｜已还提现手续费
    @Override
    protected void updateStagePlanExtraParam(String line) {
        String lockKey = "";
        try{
            StagePlan stagePlan = new StagePlan();
            List<String> fileList = Splitter.on("|").splitToList(line);
            if(Strings.isBlank(fileList.get(1))
                    || fileList.get(1).length() != fileList.get(1).getBytes(StandardCharsets.UTF_8).length){
                log.warn("JRFUND-updateStagePlanExtraParam极融还款计划文件解析跳过,{}",line);
                return ;
            }
            log.info("JRFUND-updateStagePlanExtraParam极融还款计划文件解析,{}",line);
            StagePlan plan = stagePlanService.getStagePlanWithBlobsByLoanNo(fileList.get(1), Integer.valueOf(fileList.get(3)));
            if (null != plan) {
                StageOrder stageOrder  = stageOrderService.getStageOrderByStageOrderNo(plan.getStageOrderNo());
                if (stageOrder == null) {
                    log.warn("二清计划更新，未发现次订单,{}", JSON.toJSONString(line));
                    return;
                }
                lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
                distributedLock.lock(lockKey);
                // 订单结清
                if (!StageOrderStatus.PAY_OFF.toString().equals(stageOrder.getFundStatus())
                        && StagePlanStatusEnum.PAY_OFF.name().equals(convertStatus(fileList.get(2)))) {
                    StageOrder order = new StageOrder();
                    order.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                    order.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                    order.setFundRepayTime(DateUtils.stringToDate(fileList.get(6), DateStyle.YYYY_MM_DD));
                    stageOrderService.updateOrderByOrderNo(order, plan.getStageOrderNo());
                }
                // 分期结清
                if (!StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus())
                        && StagePlanStatusEnum.PAY_OFF.name().equals(fileList.get(4))) {
                    stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                    stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
                    stagePlan.setFundRepaidTime(DateUtils.stringToDate(fileList.get(6), DateStyle.YYYY_MM_DD));
                    stagePlan.setHbRepaidTime(DateUtils.stringToDate(fileList.get(6), DateStyle.YYYY_MM_DD));
                    stagePlan.setActualAmount(Integer.valueOf(fileList.get(26)));
                }
                if(StagePlanStatusEnum.PAY_OFF.name().equals(plan.getFundStatus())){
                    log.info("极融JRFUND结清订单不再更新，{}",plan.getStagePlanNo());
                    return;
                }
                stagePlan.setId(plan.getId());
                stagePlan.setExtraParam(buildJrExtraParam(plan, fileList));
                log.info("极融JRFUND更新分期成分,{}",JSONObject.toJSONString(stagePlan));
                stagePlanService.updateStagePlanSelective(stagePlan);
                // 更新RepayPlan
                handleRepayPlan(fileList);
            } else {
                log.warn("极融JRFUND找不到还款计划文件:{}", line);
            }
        } catch (Exception e) {
            log.warn("极融JRFUND二清同步器异常,{},{}", line, e);
        } finally {
            if (org.apache.commons.lang.StringUtils.isNotEmpty(lockKey)) {
                distributedLock.unlock(lockKey);
            }
        }
    }

    private String buildJrExtraParam(StagePlan plan, List<String> fileList) {
        String extraParam = plan.getExtraParam();
        log.info("extraParam=[{}],fileList=[{}]", extraParam, JSON.toJSONString(fileList));
        BankStagePlanBo bankStagePlanBo = new BankStagePlanBo();
        if (StringUtils.isNotBlank(extraParam) && extraParam.startsWith("20")) {
            bankStagePlanBo.setRepayDateChangeLog(extraParam);
        } else if (StringUtils.isNotBlank(extraParam)) {
            bankStagePlanBo = JSONObject.parseObject(plan.getExtraParam(), BankStagePlanBo.class);
        }

        bankStagePlanBo.setPrincipal(Integer.valueOf(fileList.get(27)));
        bankStagePlanBo.setInterest(Integer.valueOf(fileList.get(28)));
        bankStagePlanBo.setShdPayPenalty(Integer.valueOf(fileList.get(13)));
        bankStagePlanBo.setRealPayPenalty(Integer.valueOf(fileList.get(31)));
        bankStagePlanBo.setShdPayProcedureFee(Integer.parseInt(fileList.get(12)));
        bankStagePlanBo.setRealPayProcedureFee(Integer.parseInt(fileList.get(30)));
        bankStagePlanBo.setExceedDays(StringUtils.isBlank(fileList.get(7))
                                        || StringUtils.equals("null", fileList.get(7))
                                    ? 0 : Integer.parseInt(fileList.get(7)));

        return JSONObject.toJSONString(bankStagePlanBo);
    }

    /**
     * 状态转换
     * @param status
     * @return
     */
    private static String convertStatus(String status) {
        if (StringUtils.equalsIgnoreCase("L", status)) {
            return "LENDING";
        }
        if (StringUtils.equalsIgnoreCase("P", status)) {
            return "PAY_OFF";
        }
        return status;
    }

    /**
     * 二清还款计划更新
     * @param fileList
     */
    private void handleRepayPlan(List<String> fileList) throws ParseException {
                // 还款计划文件拿到的是loan_no
                StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(fileList.get(1));
                if (stageOrder == null) {
                    log.warn("极融JRFUND二清计划更新，未发现该订单,{}", JSON.toJSONString(fileList.get(1)));
                    return;
                }
                // 原始还款计划
                RepayPlanItemBo origRepayPlan = checkAndSyncPlan(stageOrder, Integer.parseInt(fileList.get(3)));
                RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
                BeanUtils.copyProperties(origRepayPlan, changeItemBo);
                if (StagePlanStatusEnum.PAY_OFF.toString().equals(fileList.get(4))) {
                    changeItemBo.setFundStatus((byte) 3);
                    changeItemBo.setFundRepaidTime(new SimpleDateFormat("yyyy-MM-dd").parse(fileList.get(6)));
                }
        // 应还成分
                // 应还总金额
                changeItemBo.setDueTotalAmount(Integer.parseInt(fileList.get(8)));
                // 应还本金
                changeItemBo.setDuePrincipal(Integer.parseInt(fileList.get(9)));
                // 应还利息
                changeItemBo.setDueInterest(Integer.parseInt(fileList.get(10)));
                // 应还手续费
                changeItemBo.setDueFee(Optional.ofNullable(fileList.get(11)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 应还服务费 -保费
                changeItemBo.setDueCharge(Optional.ofNullable(fileList.get(12)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 应还罚息
                changeItemBo.setDuePenalty(Optional.ofNullable(fileList.get(13)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 应还保费/担保费
                changeItemBo.setDueBreachEarlySettle(0);
                // 应还滞纳金
                changeItemBo.setDueBreachOverdue(Optional.ofNullable(fileList.get(15)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 应还提现手续费
                changeItemBo.setDueReduAmount(0);
        // 未还成分
                // 未还总金额
                changeItemBo.setUnpaidTotalAmount(Integer.parseInt(fileList.get(17)));
                // 未还本金
                changeItemBo.setUnpaidPrincipal(Integer.parseInt(fileList.get(18)));
                // 未还利息
                changeItemBo.setUnpaidInterest(Integer.parseInt(fileList.get(19)));
                // 未还手续费
                changeItemBo.setUnpaidFee(Optional.ofNullable(fileList.get(20)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 未还服务费
                changeItemBo.setUnpaidCharge(Optional.ofNullable(fileList.get(21)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 未还罚息
                changeItemBo.setUnpaidPenalty(Optional.ofNullable(fileList.get(22)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 未还保费/担保费
                changeItemBo.setUnpaidBreachEarlySettle(0);
                // 未还滞纳金
                changeItemBo.setUnpaidBreachOverdue(Optional.ofNullable(fileList.get(24)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 未还提现手续费
                changeItemBo.setUnpaidReduAmount(0);

                changeItemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
                // 实结成分
                // 已还总金额
                changeItemBo.setActualRepaidTotalAmount(Integer.parseInt(fileList.get(26)));
                // 已还本金
                changeItemBo.setActualRepaidPrincipal(Integer.parseInt(fileList.get(27)));
                // 已还利息
                changeItemBo.setActualRepaidInterest(Integer.parseInt(fileList.get(28)));
                // 已还手续费
                changeItemBo.setActualRepaidFee(Optional.ofNullable(fileList.get(29)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 已还服务费
                changeItemBo.setActualRepaidCharge(Optional.ofNullable(fileList.get(30)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 已还罚息
                changeItemBo.setActualRepaidPenalty(Optional.ofNullable(fileList.get(31)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 已还保费/担保费
                changeItemBo.setActualRepaidBreachEarlySettle(0);
                // 已还滞纳金
                changeItemBo.setActualRepaidBreachOverdue(Optional.ofNullable(fileList.get(33)).filter(s-> Strings.isNotBlank(s)).map(s-> Integer.valueOf(s)).orElse(0));
                // 已还提现手续费

                changeItemBo.setActualLabel(ClearingRepayLabelEnum.REPAY_PLAN.getCode());
                changeItemBo.setLastActualRepaidDate(
                        DateUtils.dateToString(changeItemBo.getFundRepaidTime(), DateStyle.YYYY_MM_DD));
                ClearingExtraComponentBo clearingExtraComponentBo = ClearingCommonHelper
                        .getClearingExtraComponentBo(changeItemBo.getExtraComponent());
                if (org.apache.commons.lang.StringUtils.isEmpty(clearingExtraComponentBo.getDeductChannel())) {
                    clearingExtraComponentBo.setDeductChannel(stageOrder.getFund());
                    changeItemBo.setExtraComponent(JSON.toJSONString(clearingExtraComponentBo));
                }
                // 检测未变更的还款计划剔除
                if (!checkUnChangeRepayPlan(changeItemBo, origRepayPlan)) {
                    log.info("极融JRFUND检测未变更的还款计划剔除,{}",JSONObject.toJSONString(changeItemBo));
                    return;
                }
                log.info("极融JRFUND变更的还款计划,{}",JSONObject.toJSONString(changeItemBo));
                updateRepayPlan(changeItemBo, origRepayPlan);
    }

    private boolean checkUnChangeRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        return ClearingCompareHelper.checkIfChangeRepayPlan(origRepayPlan, currentRepayPlan, ClearingCompareHelper.COMPARE_REPAY_SUCCESS);

    }

    private void updateRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        clearingRepayRepository.updateRepayPlanByDueAdjust(currentRepayPlan, origRepayPlan);

    }

    /**
     * 检测是否存在还款计划
     * 不存在则同步
     *
     * @param stageOrder
     * @param stage
     */
    private RepayPlanItemBo checkAndSyncPlan(StageOrder stageOrder, int stage) {
        RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        if (origRepayPlan == null) {
            clearingSyncPlanService.syncPlan(ClearingSyncPlanContext.builder().stageOrder(stageOrder).build());
            return repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        }
        return origRepayPlan;
    }
}
