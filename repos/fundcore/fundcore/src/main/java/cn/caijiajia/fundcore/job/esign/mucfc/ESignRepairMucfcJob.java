//package cn.caijiajia.fundcore.job.esign.mucfc;
//
//import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
//import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
//import cn.caijiajia.fundcore.configuration.Configs;
//import cn.caijiajia.fundcore.domain.StageOrder;
//import cn.caijiajia.fundcore.domain.StageOrderExample;
//import cn.caijiajia.fundcore.domain.StagePlan;
//import cn.caijiajia.fundcore.domain.StagePlanExample;
//import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
//import cn.caijiajia.fundcore.mapper.StageOrderMapper;
//import cn.caijiajia.fundcore.mapper.StagePlanMapper;
//import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
//import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
//import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
//import cn.caijiajia.fundcore.util.DateStyle;
//import cn.caijiajia.fundcore.util.DateUtils;
//import cn.caijiajia.fundcore.util.MoneyUtil;
//import cn.caijiajia.loanutil.enums.BankEnum;
//import cn.caijiajia.schedulerplus.client.JobInfo;
//import com.google.common.collect.Lists;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections.CollectionUtils;
//import org.joda.time.DateTime;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.math.BigDecimal;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.Date;
//import java.util.List;
//
///**
// * 招联补单调度
// *
// * @Date 2019-12-24
// */
//@Slf4j
//@JobInfo(jobName = "eSignRepairMucfcJob")
//public class ESignRepairMucfcJob extends FundcoreJobExecutor {
//
//    @Autowired
//    private StageOrderService stageOrderService;
//    @Autowired
//    private Configs configs;
//    @Autowired
//    private StagePlanMapper stagePlanMapper;
//    @Autowired
//    private StagePlanService stagePlanService;
//    @Autowired
//    private StageOrderMapper stageOrderMapper;
//
//    @Override
//    protected String analysisDbKey(String externalData) {
//        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.MUCFC.name());
//        return externalData;
//    }
//
//    @Override
//    protected void executeInternal(String externalData) {
//        Date date = DateUtils.stringToDate(externalData, DateStyle.YYYYMMDD);
//        List<StagePlan> stagePlanList = new ArrayList<>();
//        if (configs.getMucfcFixData() != null && CollectionUtils.isNotEmpty(configs.getMucfcFixData())) {
//            List<String> orders = configs.getMucfcFixData();
//            for (String order : orders) {
//                StagePlanExample stagePlanExample = new StagePlanExample();
//                stagePlanExample.createCriteria().andStageOrderNoEqualTo(order).andFundRepaidTimeEqualTo(date);
//                stagePlanList.addAll(stagePlanMapper.selectByExample(stagePlanExample));
//            }
//        } else {
//            List<StagePlan> stagePlans = stagePlanMapper.selectRepaidTime(date);
//            stagePlanList.addAll(stagePlans);
//        }
//
//        for (StagePlan stagePlan : stagePlanList) {
//
//            log.info("招联修复交易金额问题：{}", stagePlan.getStageOrderNo());
//            String stageOrderNo = stagePlan.getStageOrderNo();
//            // 获取订单信息
//            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
//
//            StagePlanExample stagePlanExample = new StagePlanExample();
//            stagePlanExample.createCriteria().andStageOrderNoEqualTo(stageOrderNo).andFundRepaidTimeEqualTo(date);
//            List<StagePlan> fundIsLenging = stagePlanMapper.selectByExample(stagePlanExample);
//
//            //本次实还利息
//            long days = 0;
//            //本次实还利息
//            Integer realInterest = 0;
//            //剩余未还本金
//            Integer residuePrincipal = 0;
//            for (StagePlan plan : fundIsLenging) {
//
//                boolean isSettleUpAt = true;
//                //获取最小的其次信息
//                List<Integer> integerList = Lists.transform(fundIsLenging, StagePlan::getStageNo);
//                StagePlan minPlan = stagePlanService.getStagePlanByLoanReceiptNo(stageOrder.getLoanReceiptNo(), Collections.min(integerList));
//
//                //防止生成多条借据明细
//                if (!plan.getId().equals(minPlan.getId()) && stageOrder.getSettleUpAt() != null) {
//                    //最小一期在宽限期内
//                    if (stageOrderService.isSettleUpAt(3, minPlan, stageOrder) && !(DateUtils.getIntervalDays(plan.getRepayDate(), stageOrder.getSettleUpAt()) < 32)) {
//                        isSettleUpAt = false;
//                    } else if (!stageOrderService.isSettleUpAt(3, minPlan, stageOrder) && DateUtils.compareDate(minPlan.getRepayDate(), stageOrder.getSettleUpAt()) != 0) {
//                        isSettleUpAt = false;
//                    }
//                }
//
//                boolean isSettleUpAt1 = stageOrderService.isSettleUpAt(3, plan, stageOrder);
//                if (DateUtils.compareDate(plan.getRepayDate(), stageOrder.getSettleUpAt()) == 0) {
//                    isSettleUpAt1 = true;
//                }
//
//                if (isSettleUpAt) {
//                    if (StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus()) && StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getFundStatus()) && !isSettleUpAt1) {
//
//                        //资金占用天数，用还款时间减去上一期还款日
//                        if (plan.getStageNo() > 1) {
//                            StagePlan stagePlan1 = stagePlanService.getStagePlan(stageOrderNo, plan.getStageNo() - 1);
//                            days = DateUtils.betweenDays(stageOrder.getSettleUpAt(), stagePlan1.getRepayDate());
//                        } else {
//                            days = DateUtils.betweenDays(stageOrder.getSettleUpAt(), new DateTime(plan.getRepayDate()).minusMonths(1).plusDays(1).toDate()) + 1;
//                        }
//
//                        for (StagePlan plan01 : fundIsLenging) {
//                            if (DateUtils.compareDate(plan01.getRepayDate(), plan.getRepayDate()) >= 0) {
//                                residuePrincipal += plan01.getPrincipal();
//                            }
//                        }
//                        if (31 > days && days > 0) {
//                            //结清的还款利息 = 资方利率/360 * 占用天数 * 剩余应还本金   保留两位小数
//                            realInterest = new BigDecimal(9)
//                                    .divide(BigDecimal.valueOf(100))
//                                    .divide(BigDecimal.valueOf(360), 6, BigDecimal.ROUND_HALF_UP)
//                                    .multiply(BigDecimal.valueOf(days))
//                                    .multiply(MoneyUtil.fen2Yuan(residuePrincipal)).setScale(2, BigDecimal.ROUND_HALF_UP)
//                                    .multiply(BigDecimal.valueOf(100)).intValue();
//                        }
//                        updateSettleStagePlanActualAmt(plan, realInterest, fundIsLenging);
//                    } else {
//                        updateSingleStagePlanActualAmt(plan);
//                    }
//                }
//            }
//        }
//
//        List<StageOrder> stageOrderList = stageOrderMapper.selectFundStatus();
//        for (StageOrder stageOrder : stageOrderList) {
//            log.info("修改order表fundStatus状态:{}", stageOrder.getStageOrderNo());
//            if (StagePlanStatusEnum.LENDING.name().equals(stageOrder.getFundStatus())) {
//                StageOrderExample stageOrderExample = new StageOrderExample();
//                stageOrderExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo());
//                StageOrder updateStageOrder = new StageOrder();
//                updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
//                stageOrderMapper.updateByExampleSelective(updateStageOrder, stageOrderExample);
//            }
//        }
//    }
//
//    private void updateSettleStagePlanActualAmt(StagePlan plan, Integer realInterest, List<StagePlan> fundIsLenging) {
//        for (StagePlan stagePlan : fundIsLenging) {
//            if (stagePlan.getStageNo() >= plan.getStageNo()) {
//                StagePlan settlePlan = new StagePlan();
//                settlePlan.setId(stagePlan.getId());
//                if (stagePlan.getId().equals(plan.getId())) {
//                    settlePlan.setActualAmount(stagePlan.getPrincipal() + realInterest);
//                } else {
//                    settlePlan.setActualAmount(stagePlan.getPrincipal());
//                }
//                settlePlan.setUpdatedAt(new Date());
//                stagePlanService.updateStagePlanSelective(settlePlan);
//            }
//        }
//    }
//
//    private void updateSingleStagePlanActualAmt(StagePlan stagePlan) {
//        StagePlan updatePlan = new StagePlan();
//        updatePlan.setId(stagePlan.getId());
//        updatePlan.setActualAmount(stagePlan.getTotalAmount());
//        updatePlan.setUpdatedAt(new Date());
//        stagePlanService.updateStagePlanSelective(updatePlan);
//    }
//
//}