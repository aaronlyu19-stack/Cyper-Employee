//package cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.zbbank;
//
//import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
//import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
//import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
//import cn.caijiajia.framework.exceptions.CjjServerException;
//import cn.caijiajia.fundcore.annotation.SupportBank;
//import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
//import cn.caijiajia.fundcore.configuration.Configs;
//import cn.caijiajia.fundcore.constant.ErrorResponse;
//import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
//import cn.caijiajia.fundcore.domain.StageOrder;
//import cn.caijiajia.fundcore.domain.StagePlan;
//import cn.caijiajia.fundcore.domain.StagePlanExample;
//import cn.caijiajia.fundcore.mapper.StagePlanMapper;
//import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
//import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
//import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
//import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
//import cn.caijiajia.fundcore.service.fundcore.file.analysis.repay.detail.AbstractRepayDetailAnalysisService;
//import cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.repaydetail.resolve.IRepayDetailResolveService;
//import cn.caijiajia.fundcore.util.DateStyle;
//import cn.caijiajia.loanutil.enums.BankEnum;
//import com.alibaba.fastjson.JSON;
//import com.google.common.collect.Lists;
//import lombok.extern.slf4j.Slf4j;
//import org.apache.commons.collections.CollectionUtils;
//import org.apache.commons.collections.MapUtils;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.commons.lang3.time.DateUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import java.math.BigDecimal;
//import java.util.*;
//import java.util.stream.Collectors;
//import java.util.stream.IntStream;
//import java.util.stream.Stream;
//
///**
// * 众邦银行代偿后还款分期信息解析
// */
//@Slf4j
//@Service
//@SupportBank(BankEnum.ZBBANK)
//public class ZbbankRepayDetailAnalysisService extends AbstractRepayDetailAnalysisService implements IRepayDetailResolveService {
//
//    private static final String SPLIT_SYMBOL = "#";
//
//    @Autowired
//    private StageOrderService stageOrderService;
//    @Autowired
//    private RepayPlanService repayPlanService;
//    @Autowired
//    private StagePlanMapper stagePlanMapper;
//    @Autowired
//    private RepayDetailLogService repayDetailLogService;
//    @Autowired
//    private Configs configs;
//
//    private static final String SYMBOL = "|@|";
//
//    @Override
//    public List<String> getStagePlans(Date execDt) {
//        List<StagePlan> stagePlans;
//        //第一次要给之前全量数据
//        Map<String, Object> objectMap = configs.getBankProperties().get(DbKeyThreadlocalStore.getBankThreadLocal());
//        if (MapUtils.isNotEmpty(objectMap) && ((Boolean) objectMap.getOrDefault("firstFlag", false)).booleanValue()) {
//            return getFirstAllStageOrderNoAndStageNo(execDt);
//        } else {
//            stagePlans = getRepayPlan(execDt);
//        }
//        return stagePlans.stream().map(plan -> plan.getStageOrderNo() + "#" + plan.getStageNo())
//                .collect(Collectors.toList());
//    }
//
//    private List<String> getFirstAllStageOrderNoAndStageNo(Date execDt) {
//        StagePlanExample stagePlanExample = new StagePlanExample();
//        stagePlanExample.createCriteria().andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
//                .andRepayDateLessThanOrEqualTo(execDt);
//        List<StagePlan> plans = stagePlanMapper.selectByExample(stagePlanExample);
//
//        Set<String> stageOrderNoandStage = new HashSet<>();
//        plans.forEach(stagePlan -> {
//            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
//            if (StringUtils.equals(StageOrderStatus.PAY_OFF.name(), stageOrder.getHbStatus())) {
//                IntStream.rangeClosed(1, stageOrder.getTotalStage())
//                        .forEach(stageNo -> stageOrderNoandStage.add(stageOrder.getStageOrderNo() + "#" + stageNo));
//            } else {
//                stageOrderNoandStage.add(stageOrder.getStageOrderNo() + "#" + stagePlan.getStageNo());
//            }
//        });
//
//        return new ArrayList<>(stageOrderNoandStage);
//    }
//
//    /**
//     * 获取需要上传给资方的数据
//     */
//    private List<StagePlan> getRepayPlan(Date execDate) {
//
//        //前一日发生的还款行为
//        List<StagePlan> paidStagePlanList = getPaidStagePlan(execDate);
//        //逾期未还的分期
//        List<StagePlan> unpaidStagePlanList = getOverUnPaidStagePlan(execDate);
//
//        return Stream.of(paidStagePlanList, unpaidStagePlanList)
//                .flatMap(Collection::stream)
//                .collect(Collectors.toList());
//    }
//
//    //逾期未还的分期
//    private List<StagePlan> getOverUnPaidStagePlan(Date execDate) {
//        StagePlanExample unpaid = new StagePlanExample();
//        unpaid.createCriteria().andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
//                .andHbStatusEqualTo(StagePlanStatusEnum.LENDING.name())
//                .andRepayDateLessThan(execDate);
//
//        return stagePlanMapper.selectByExample(unpaid);
//    }
//
//    //前一日发生的所有还款行为
//    private List<StagePlan> getPaidStagePlan(Date execDate) {
//        StagePlanExample paid = new StagePlanExample();
//        paid.createCriteria().andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal())
//                .andHbStatusEqualTo(StagePlanStatusEnum.PAY_OFF.name())
//                .andHbRepaidTimeBetween(cn.caijiajia.fundcore.util.DateUtils.addDay(execDate, -1), execDate);
//
//        return stagePlanMapper.selectByExample(paid);
//    }
//
//    @Override
//    public String analysis(String bank, String orderPlusStageNo) {
//
//        try {
//            String[] orderAndStage = orderPlusStageNo.split(SPLIT_SYMBOL);
//            if (orderAndStage.length != 2) {
//                throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "错误的格式");
//            }
//            // 订单号
//            String stageOrderNo = orderAndStage[0];
//            // 还款计划期号
//            int stageNo = Integer.parseInt(orderAndStage[1]);
//
//            //订单信息
//            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
//            //repay_plan
//            RepayPlanItemBo repayplan = repayPlanService.getRepayPlan(order.getId().longValue(), stageNo);
//
//            StringBuilder sb = new StringBuilder();
//            // 借据号
//            sb.append(order.getLoanReceiptNo()).append(SYMBOL);
//            //期序
//            sb.append(repayplan.getStageNo()).append(SYMBOL);
//            //贷款总本金
//            sb.append(getPublicAmount(order.getAmount())).append(SYMBOL);
//            //前置费用
//            sb.append("0.00").append(SYMBOL);
//            // 应还日期
//            sb.append(cn.caijiajia.fundcore.util.DateUtils.dateToString(repayplan.getAgreedRepayDate(), DateStyle.YYYYMMDD)).append(SYMBOL);
//            // 实还日期
//            sb.append(cn.caijiajia.fundcore.util.DateUtils.dateToString(repayplan.getHbRepaidTime(), DateStyle.YYYYMMDD)).append(SYMBOL);
//            // 应还本金
//            sb.append(getPublicAmount(repayplan.getDuePrincipal())).append(SYMBOL);
//            // 应还利息
//            sb.append(getPublicAmount(repayplan.getDueInterest())).append(SYMBOL);
//            //区分还款数据和逾期数据,hb_status = 3为分期结清
//            if (repayplan.getHbStatus() == 3) {
//                compactPaidPlan(sb, order, repayplan);
//            } else {
//                compactOverDueUnpaidPlan(sb, order, repayplan);
//            }
//
//            return sb.toString();
//        } catch (Exception e) {
//            return null;
//        }
//    }
//
//
//    /**
//     * 拼装已还数据
//     *
//     * @param sb
//     * @param order
//     * @param repayplan
//     */
//    private void compactPaidPlan(StringBuilder sb, StageOrder order, RepayPlanItemBo repayplan) {
//
//        //repay_detail_log,只要有还款都有记录
//        List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBsList = repayDetailLogService.queryRepayDetailsWithBLOBS(
//                order.getStageOrderNo(), Lists.newArrayList(repayplan.getStageNo()));
//        RepayDetailLogWithBLOBs repayDetailLogWithBLOBs = CollectionUtils.isEmpty(repayDetailLogWithBLOBsList)
//                ? null
//                : repayDetailLogWithBLOBsList.stream().max(Comparator.comparing(RepayDetailLogWithBLOBs::getId))
//                .orElse(null);
//        if (repayDetailLogWithBLOBs == null) {
//            log.warn("ZbbankRepayDetailAnalysisService-不存在入账记录，{}, {}", repayplan.getStageOrderNo(), repayplan.getStageNo());
//            throw new CjjServerException(ErrorResponse.STAGE_PLAN_NOT_FOUND_CODE, "入账记录不存在:" + repayplan.getStageOrderNo());
//        }
//        //入账信息明细
//        IncomeNotify.NotifyPlan notifyPlan = JSON.parseObject(repayDetailLogWithBLOBs.getRsvTxt1(), IncomeNotify.NotifyPlan.class);
//
//        //实还成分
//        Integer actualPrincipal = Optional.ofNullable(repayplan.getActualRepaidPrincipal()).orElse(0);
//        Integer actualInterest = Optional.ofNullable(repayplan.getActualRepaidInterest()).orElse(0);
//        // 实还总金额 = max(客账该期实还总金额,（资账该期实还本金+资账该期实还利息）)
//        Integer actualTotal = Objects.isNull(repayplan.getActualRepaidTotalAmount()) ? 0 : Optional.ofNullable(repayplan.getActualRepaidTotalAmount()).orElse(0);
//        // 实还本息外费用 = max( 客账该期实还总金额-（资账该期实还本金+资账该期实还利息）,0)
//        //实还本息外费用= 实还总金额 - 实还本金 - 实还利息
//        Integer actualFee = actualTotal - actualPrincipal - actualInterest;
//
//        //================================== 应还成分start ==================================
//        // 应还本息外费用 = max( 客账该期应还总金额-（资账该期应还本金+资账该期应还利息）,0)
//        sb.append(getPublicAmount(actualFee)).append(SYMBOL);
//        // 应还总金额 = max(客账该期应还总金额,（资账该期应还本金+资账该期应还利息）)
//        sb.append(getPublicAmount(actualTotal)).append(SYMBOL);
//        //================================== 应还成分end ==================================
//
//        //================================== 实还成分start ==================================
//        // 实还本金（单位:元）
//        sb.append(getPublicAmount(actualPrincipal)).append(SYMBOL);
//        // 实还利息（单位:元）
//        sb.append(getPublicAmount(actualInterest)).append(SYMBOL);
//        sb.append(getPublicAmount(actualFee)).append(SYMBOL);
//        // 实还总金额 = max(客账该期实还总金额,（资账该期实还本金+资账该期实还利息）)
//        sb.append(getPublicAmount(actualTotal)).append(SYMBOL);
//        //================================== 实还成分end ==================================
//
//
//        //================================== 剩余未还成分start ==================================
//        // 剩余应还本金 = 应还本金 - 实还本金
//        sb.append(getPublicAmount(repayplan.getUnpaidPrincipal())).append(SYMBOL);
//        // 剩余应还利息 = 应还利息 - 实还利息
//        sb.append(getPublicAmount(repayplan.getUnpaidInterest())).append(SYMBOL);
//        // 剩余应还本息外费用 = 应还本息外费用 - 实还本息外费用
//        sb.append("0.00").append(SYMBOL);
//        // 剩余应还总金额 = 应还总金额 - 实还总金额
//        sb.append("0.00").append(SYMBOL);
//        //================================== 剩余未还成分end ==================================
//
//        // 还款类型
//        sb.append(getRepayType(order, repayplan)).append(SYMBOL);
//    }
//
//    /**
//     * 逾期数据
//     *
//     * @param sb
//     * @param order
//     * @param repayplan
//     */
//    private void compactOverDueUnpaidPlan(StringBuilder sb, StageOrder order, RepayPlanItemBo repayplan) {
//        // 应还本息外费用 = max(客账该期应还总金额-（资账该期应还本金+资账该期应还利息）,0)
//        sb.append("0.00").append(SYMBOL);
//        // 应还总金额 = max(客账该期应还总金额,（资账该期应还本金+资账该期应还利息）)
//        sb.append(getPublicAmount(repayplan.getDuePrincipal() + repayplan.getDueInterest())).append(SYMBOL);
//
//        //实还成分
//        Integer actualPrincipal = Optional.ofNullable(repayplan.getActualRepaidPrincipal()).orElse(0),
//                actualInterest = Optional.ofNullable(repayplan.getActualRepaidInterest()).orElse(0),
//                //实还本息外费用 = max(客账该期实还总金额-（资账该期实还本金+资账该期实还利息）,0)
//                actualFee = Optional.ofNullable(repayplan.getActualRepaidPenalty()).orElse(0),
//                actualTotal = Optional.ofNullable(repayplan.getActualRepaidTotalAmount()).orElse(0);
//
//        // 实还本金（单位:元）
//        sb.append(getPublicAmount(actualPrincipal)).append(SYMBOL);
//        // 实还利息（单位:元）
//        sb.append(getPublicAmount(actualInterest)).append(SYMBOL);
//        sb.append(getPublicAmount(actualFee)).append(SYMBOL);
//        // 实还总金额 = max(客账该期实还总金额,（资账该期实还本金+资账该期实还利息）)
//        sb.append(getPublicAmount(actualTotal)).append(SYMBOL);
//        // 剩余应还本金 = 应还本金 - 实还本金
//        sb.append(getPublicAmount(repayplan.getUnpaidPrincipal())).append(SYMBOL);
//        // 剩余应还利息 = 应还利息 - 实还利息
//        sb.append(getPublicAmount(repayplan.getUnpaidInterest())).append(SYMBOL);
//        // 剩余应还本息外费用 = 应还本息外费用 - 实还本息外费用
//        sb.append("0.00").append(SYMBOL);
//        // 剩余应还总金额 = 应还总金额 - 实还总金额
//        sb.append(getPublicAmount(Optional.ofNullable(repayplan.getDueTotalAmount()).orElse(0) - actualTotal)).append(SYMBOL);
//        // 还款类型
//        sb.append(getRepayType(order, repayplan)).append(SYMBOL);
//    }
//
//    /**
//     * 1：待还款，2：正常还款，3：部分还款，4：逾期还款，5：逾期部分还款，6：提前结清，10：其他
//     *
//     * @param stageOrder
//     * @param repayPlan
//     * @return
//     */
//    private String getRepayType(StageOrder stageOrder, RepayPlanItemBo repayPlan) {
//        //提前结清
//        if (StringUtils.equals(stageOrder.getHbStatus(), StageOrderStatus.PAY_OFF.name())) {
//            return "6";
//        }
//        //部分还款
//        Byte hbStatus = repayPlan.getHbStatus();
//        if (hbStatus == 2) {
//            return "3";
//        }
//        //待还款
//        if (hbStatus == 1) {
//            return "1";
//        }
//        //正常还款
//        if (hbStatus == 3 && repayPlan.getAgreedRepayDate().compareTo(DateUtils.truncate(repayPlan.getHbRepaidTime(), Calendar.DATE)) == 0) {
//            return "2";
//        }
//        //逾期还款
//        if (hbStatus == 3 && repayPlan.getAgreedRepayDate().compareTo(DateUtils.truncate(repayPlan.getHbRepaidTime(), Calendar.DATE)) < 0) {
//            return "4";
//        }
//        return "10";
//    }
//
//    String getPublicAmount(Integer amount) {
//        if (amount == null) return "0";
//        BigDecimal decimal = new BigDecimal(amount).movePointLeft(2);
//
//        if (decimal.compareTo(new BigDecimal(0)) < 0) {
//            return "0.00";
//        }
//        return decimal.toString();
//    }
//}
