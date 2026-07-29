package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.mucfc;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created by huangshimin on 2019-08-28.
 */
@Slf4j
@Service
@SupportBank(BankEnum.MUCFC)
public class MucfcRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService {
    private static final String SPLIT_SYMBOL = "#";
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;

    @Override
    public String analysis(String bank, String orderPlusStageNo) {
        String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
        if (orderAndStage.length != 2) {
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
        }
        // 订单号
        String stageOrderNo = orderAndStage[0];
        // 还款计划期号
        int stageNo = Integer.parseInt(orderAndStage[1]);
        // 还款计划
        StagePlan stagePlan = stagePlanService.getStagePlan(stageOrderNo, stageNo);
        if (stagePlan == null) {
            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "还款计划不存在:" + stageOrderNo);
        }

        if (stagePlan.getIsMargin() != null && stagePlan.getIsMargin()) {
            return "";
        }
        Integer compensateDays = configs.getFundcoreRepayGracePeriod().get(BankEnum.MUCFC.toString());

        // 获取订单信息
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);

        // 获取所有信息
        List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);

        //首先判断进来的还款分期是否是宽限期还款
        boolean isCompensateRepay = decideIsCompensateRepay(compensateDays,stagePlan);


        //查询所有资方状态是lending的
        List<StagePlan> fundIsLenging = stagePlanList.stream().filter(plan -> {
            if (StagePlanStatusEnum.LENDING.toString().equals(plan.getFundStatus())) {
                return true;
            }
            return false;
        }).collect(Collectors.toList());

        //是结清的话，就把所有资方状态是lending的分期其次找出来
        List<Integer> integerList = Lists.transform(fundIsLenging, StagePlan::getStageNo);
        //获取最小的其次信息
        StagePlan plan = stagePlanService.getStagePlanByLoanReceiptNo(stageOrder.getLoanReceiptNo(), Collections.min(integerList));

        //防止生成多条借据明细
        if (!stagePlan.getId().equals(plan.getId()) && stageOrder.getSettleUpAt() != null) {
            //最小一期在宽限期内
            if (stageOrderService.isSettleUpAt(compensateDays, plan, stageOrder) && !(DateUtils.getIntervalDays(stagePlan.getRepayDate(), stageOrder.getSettleUpAt()) < 32)) {
                return "";
            } else if (!stageOrderService.isSettleUpAt(compensateDays, plan, stageOrder)) {
                if (DateUtils.compareDate(plan.getRepayDate(), stageOrder.getSettleUpAt()) > 0) {
                    return "";
                }else if (DateUtils.compareDate(plan.getRepayDate(), stageOrder.getSettleUpAt()) == 0 && DateUtils.getIntervalDays(stagePlan.getRepayDate(), stageOrder.getSettleUpAt()) > 32){
                    return "";
                }
            }
        }

        boolean isMarginRepay = isMarginRepayCheck(compensateDays, stagePlan);

        boolean isMarginRepay02 = isMarginRepayCheck(compensateDays, plan);



        //如果是最后一期就删除
        if ((stagePlan.getStageNo().equals(stageOrder.getTotalStage()) && decideIsCompensateRepay(compensateDays,plan) && integerList.size() != 1) || isMarginRepay02) {
            Iterator<StagePlan> iterator = fundIsLenging.iterator();
            Set<String> planNos = new HashSet<>();
            while (iterator.hasNext()) {
                StagePlan next = iterator.next();
                if (!next.getStagePlanNo().equals(plan.getStagePlanNo())) {
                    planNos.add(next.getStagePlanNo());
                } else {
                    iterator.remove();
                }
            }
        }

        StagePlan lastPlan = stagePlanService.getStagePlan(stageOrderNo, stageOrder.getTotalStage());
        boolean isLastSettle = lastPlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.name())
                && (DateUtils.compareDate(lastPlan.getHbRepaidTime(), lastPlan.getRepayDate()) < 0 || fundIsLenging.size() > 1);


        //剩余未还本金
        Integer residuePrincipal = 0;
        //代偿剩余本金
        Integer compensPrincipal = 0;
        //剩余未还利息
        Integer residueInterest = 0;
        //本次还款总金额
        Integer thisAmount = 0;
        //本次实还本金
        Integer realPrincipal = 0;
        //本次实还利息
        Integer realInterest = 0;
        //本次实还利息
        long days = 0;
        //是否结清
        boolean isSettle = false;
        //是否代偿
        boolean isMargin = false;
        //还款时间  时分秒
        String repayDate;
        //业务日期，格式：yyyyMMdd
        String businessDate = "";
        //流水号
        String serial;

        //判断是否结清
        boolean isSettleUpAt = stageOrderService.isSettleUpAt(compensateDays, stagePlan, stageOrder);
        if (DateUtils.compareDate(stagePlan.getRepayDate(), stageOrder.getSettleUpAt()) == 0) {
            isSettleUpAt = true;
        }

        //order表的状态是结清的
        if (StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus()) && isLastSettle && !isCompensateRepay && !isMarginRepay && !isSettleUpAt) {


            //修改结清标志
            isSettle = true;
            //资金占用天数，用还款时间减去上一期还款日
            if (stagePlan.getStageNo() > 1) {
                StagePlan stagePlan1 = stagePlanService.getStagePlan(stageOrderNo, stagePlan.getStageNo() - 1);
                days = DateUtils.betweenDays(stageOrder.getSettleUpAt(), stagePlan1.getRepayDate());
            } else {
                days = DateUtils.betweenDays(stageOrder.getSettleUpAt(), new DateTime(stagePlan.getRepayDate()).minusMonths(1).plusDays(1).toDate()) + 1;
            }
            repayDate = DateUtils.dateToString(stageOrder.getSettleUpAt(), "yyyy-MM-dd HH:mm:ss");
            businessDate = DateUtils.dateToString(stageOrder.getSettleUpAt(), "yyyyMMdd");
            for (StagePlan plan01 : fundIsLenging) {
                if (DateUtils.compareDate(plan01.getRepayDate(), stagePlan.getRepayDate()) >= 0) {
                    realPrincipal += plan01.getPrincipal();
                    residuePrincipal += plan01.getPrincipal();
                }
            }
            if (days > 0) {
                //结清的还款利息 = 资方利率/360 * 占用天数 * 剩余应还本金   保留两位小数
                realInterest = new BigDecimal(configs.getFundInterestRate().get(bank))
                        .divide(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(360), 6, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(days))
                        .multiply(MoneyUtil.fen2Yuan(residuePrincipal)).setScale(2, BigDecimal.ROUND_HALF_UP)
                        .multiply(BigDecimal.valueOf(100)).intValue();

                thisAmount = realPrincipal + realInterest;
            } else {
                thisAmount = realPrincipal + realInterest;
            }
            //重推还款文件交易流水号保持与原来推送的交易流水号一致
            if (StringUtils.isNotBlank(stagePlan.getTransSerial())) {
                serial = stagePlan.getTransSerial();
            } else {
                serial = DateUtils.dateToString(new Date(), "yyyyMMdd") + stageOrderNo;
                stagePlan.setTransSerial(serial);
            }
            updateSettleStagePlanActualAmt(stagePlan, realInterest, fundIsLenging);
        } else {
            List<StagePlan> stagePlans = stagePlanService.selectPlansGreaterThanOrEqualsToStageNo(stageOrder.getStageOrderNo(), stagePlan.getStageNo());
            for (StagePlan plan02 : stagePlans) {
                residuePrincipal += plan02.getPrincipal();
                residueInterest += plan02.getInterest();
            }
            thisAmount += stagePlan.getTotalAmount();
            realPrincipal += stagePlan.getPrincipal();
            realInterest += stagePlan.getInterest();
            if ((StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getHbStatus()) && StagePlanStatusEnum.LENDING.toString().equals(stagePlan.getFundStatus())) || isMarginRepay) {
                isMargin = true;
                days = DateUtils.betweenDays(new DateTime(stagePlan.getRepayDate()).plusDays(compensateDays+1).toDate(), new DateTime(stagePlan.getRepayDate()).minusMonths(1).plusDays(1).toDate()) + 1;
                compensPrincipal = residuePrincipal - realPrincipal;
                businessDate = DateUtils.dateToString(new DateTime(stagePlan.getRepayDate()).plusDays(compensateDays).toDate(), "yyyyMMdd");
                repayDate = DateUtils.dateToString(new DateTime(stagePlan.getRepayDate()).plusDays(compensateDays).toDate(), "yyyy-MM-dd HH:mm:ss");
            } else {
                int i = DateUtils.compareDate(stagePlan.getHbRepaidTime(), stagePlan.getRepayDate());
                if( i == -1) {
                    businessDate = DateUtils.dateToString(stagePlan.getRepayDate(), "yyyyMMdd");
                    repayDate = DateUtils.dateToString(stagePlan.getRepayDate(), "yyyy-MM-dd HH:mm:ss");
                } else {
                    repayDate = DateUtils.dateToString(stagePlan.getHbRepaidTime(), "yyyy-MM-dd HH:mm:ss");
                    businessDate = DateUtils.dateToString(stagePlan.getHbRepaidTime(), "yyyyMMdd");
                }
            }
            //重推还款文件交易流水号保持与原来推送的交易流水号一致
            if (StringUtils.isNotBlank(stagePlan.getTransSerial())) {
                serial = stagePlan.getTransSerial();
            } else {
                serial = DateUtils.dateToString(new Date(), "yyyyMMdd") + stagePlan.getStagePlanNo();
                stagePlan.setTransSerial(serial);
            }
            updateSingleStagePlanActualAmt(stagePlan);
        }

        return new StringBuilder()
                .append(stageOrder.getUid()).append("|")
                .append(stageOrderNo).append("|")
                .append(serial).append("|")
                .append(businessDate).append("|")
                .append(isMargin ? "05" : "01").append("|")
                .append("|")
                .append(isSettle ? "R02" : "R01").append("|")
                .append(repayDate).append("|")
                .append("3HBEAPP").append("|")
                .append(MoneyUtil.fen2Yuan(residuePrincipal)).append("|")
                .append("0.00").append("|")
                .append(MoneyUtil.fen2Yuan(realInterest)).append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append(MoneyUtil.fen2Yuan(thisAmount)).append("|")
                .append(MoneyUtil.fen2Yuan(realPrincipal)).append("|")
                .append("0.00").append("|")
                .append(MoneyUtil.fen2Yuan(realInterest)).append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("0.00").append("|")
                .append("103").append("|").append("|").append("|").append("|").append("|")
                .append(isMargin ? days : "").append("|")
                .append(isMargin ? MoneyUtil.fen2Yuan(compensPrincipal) : "").append("|")
                .append("D00").append("|")
                .append("01").append("|")
                .append(serial).append("|")
                .append(serial)
                .toString();
    }

    public boolean isMarginRepayCheck(Integer compensateDays, StagePlan stagePlan) {
        Date repayDate = stagePlan.getRepayDate();
        Date date = new DateTime(repayDate).plusDays(compensateDays).withTimeAtStartOfDay().toDate();
        String hbStatus = stagePlan.getHbStatus();
        Date hbRepaidTime = stagePlan.getHbRepaidTime();
        if (StagePlanStatusEnum.PAY_OFF.name().equals(hbStatus) && DateUtils.compareDate(hbRepaidTime, date) > 0) {
            return true;
        }
        return false;
    }

    public boolean decideIsCompensateRepay(Integer compensateDays, StagePlan stagePlan) {
        //优先判断查询出来的还款计划的还款是否是在宽限期内还款
        boolean isCompensateRepay = false;
        Date minRepay = stagePlan.getRepayDate();
        Date minHbRepaidTime = stagePlan.getHbRepaidTime();
        Date date = new DateTime(minRepay).plusDays(compensateDays + 1).withTimeAtStartOfDay().toDate();
        if (DateUtils.compareDate(minRepay, minHbRepaidTime) < 0 && DateUtils.compareDate(date, minHbRepaidTime) > 0) {
            isCompensateRepay = true;
        }
        return isCompensateRepay;
    }

    private void updateSettleStagePlanActualAmt(StagePlan plan, Integer realInterest, List<StagePlan> fundIsLenging) {
        for (StagePlan stagePlan : fundIsLenging) {
            if (stagePlan.getStageNo() >= plan.getStageNo()) {
                StagePlan settlePlan = new StagePlan();
                settlePlan.setTransSerial(plan.getTransSerial());
                settlePlan.setId(stagePlan.getId());
                if (stagePlan.getId().equals(plan.getId())) {
                    settlePlan.setActualAmount(stagePlan.getPrincipal() + realInterest);
                    settlePlan.setFee(realInterest);
                } else {
                    settlePlan.setActualAmount(stagePlan.getPrincipal());
                }
                settlePlan.setUpdatedAt(new Date());
                stagePlanService.updateStagePlanSelective(settlePlan);
            }
        }
    }

    private void updateSingleStagePlanActualAmt(StagePlan stagePlan) {
        StagePlan updatePlan = new StagePlan();
        updatePlan.setId(stagePlan.getId());
        updatePlan.setActualAmount(stagePlan.getTotalAmount());
        updatePlan.setTransSerial(stagePlan.getTransSerial());
        updatePlan.setUpdatedAt(new Date());
        stagePlanService.updateStagePlanSelective(updatePlan);
    }


}
