package cn.caijiajia.fundcore.service.fundcore.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.IncomeNotifyResp;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.refund.AibankdcpRefundService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PreCheckIncomeNotifyService extends AibankdcpRefundService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    private static final String  REFUNDTYPE= "refundType";
    /**
     * 前置校验
     * 不支持多bank列表
     *
     * @param incomeNotifyList
     * @return
     */
    public IncomeNotifyResp preCheck(List<IncomeNotify> incomeNotifyList) {

        try {
            Optional<IncomeNotify> filter = incomeNotifyList.parallelStream().filter(x -> StringUtils.isBlank(
                    x.getBank()) ||
                    StringUtils.isBlank(x.getStageOrderNo()) ||
                    CollectionUtils.isEmpty(x.getNotifyPlans()) ||
                    null == x.getRepaymentDate()).findAny();
            if (filter.isPresent()) {
                return new IncomeNotifyResp(StatusEnum.FAIL.name(), "bank或订单号或分期计划或还款日期缺失");
            }

            Set<String> bankSet = incomeNotifyList.parallelStream().map(IncomeNotify::getBank).collect(Collectors.toSet());
            if (bankSet.size() > 1) {
                return new IncomeNotifyResp(StatusEnum.FAIL.name(), "不支持多bank列表");
            }

            if (TransType.REFUND.name().equals(incomeNotifyList.get(0).getType())) {
                boolean valid = incomeNotifyList.parallelStream().anyMatch(x -> {
                    JSONObject ext = JSON.parseObject(x.getExt());
                    return StringUtils.isBlank(ext.getString(REFUNDTYPE)) ||
                            StringUtils.isBlank(ext.getString("refundTime")) ||
                            StringUtils.isBlank(ext.getString("expectHoldTime"));
                });

                if (valid) {
                    return new IncomeNotifyResp(StatusEnum.FAIL.name(), "退货申请缺失必要参数:refundType or refundTime or expectHoldTime");
                }
            }

            return new IncomeNotifyResp(StatusEnum.SUCCESS.name(), "校验通过");

        } catch (Exception e) {
            log.warn("入账前置校验异常，{}", JSON.toJSONString(incomeNotifyList), e);
            return new IncomeNotifyResp(StatusEnum.FAIL.name(), "入账前置校验异常");
        }

    }


    /**
     * 入账校验
     * @param incomeNotify
     * @param isSettle
     * @return
     */
    public boolean preCheck(IncomeNotify incomeNotify) {
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        // 是否回购
        if (checkIsCurrentStageOrderBuyBack(incomeNotify.getStageOrderNo(), incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()))) {
            log.info("该笔订单已满足回购条件，不再推送资方，{},", JSON.toJSONString(incomeNotify));
            // 对回购订单分期repayDetail打上标识
            incomeNotify.getNotifyPlans().forEach(notifyPlan -> {
                List<RepayDetailLogWithBLOBs> currentDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(notifyPlan.getStageOrderNo(), Arrays.asList(notifyPlan.getStageNo()), incomeNotify.getBizSerial());
                if (CollectionUtils.isNotEmpty(currentDetailLogs)) {
                    RepayDetailLogWithBLOBs repayDetailLogWithBLOBs = currentDetailLogs.get(0);
                    repayDetailLogWithBLOBs.setRsvTxt1(IncomeNotifyDetailResp.IncomeStatus.IGNORE.name());
                    repayDetailLogService.updateDetailLogByBizSerialAndStageNoAndOrderNo(repayDetailLogWithBLOBs, incomeNotify.getBizSerial(), notifyPlan.getStageNo(), notifyPlan.getStageOrderNo());
                }
            });
            return false;
        }

        // 对资是否已处理
        if (stagePlanService.isStagePlanFundPayOff(incomeNotify.getStageOrderNo(), stageNos)) {
            log.warn("还款资方结果已处理，不推信息流：{}" , JSON.toJSONString(incomeNotify));
            return false;
        }

        // 是否部分还款
        if (checkIsPartRepay(incomeNotify)) {
            log.info("本次请求属于部分还款，aibankdcp不支持部分还款，{}", JSON.toJSONString(incomeNotify));
            return false;
        }

        return true;
    }

    /**
     * 校验是否已处理
     * @param incomeNotify
     * @return
     */
    public boolean checkInfoFinished(IncomeNotify incomeNotify) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        incomeNotify.setUid(stageOrder.getUid());

        if (StageOrderStatus.PAY_OFF.name().equals(stageOrder.getHbStatus())) {
            return true;
        }

        List<Integer> stageNoList = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), Lists.newArrayList(stageNoList));
        long count = stagePlans.stream().filter(stagePlan -> stagePlan.getHbStatus().equals(StageOrderStatus.PAY_OFF.name())).count();
        return incomeNotify.getNotifyPlans().size() == count;
    }

    /**
     * 校验是否处理中
     * @param incomeNotify
     * @return
     */
    public boolean checkIsProcessing(IncomeNotify incomeNotify) {
        // 部分退货
        if (isRefund(incomeNotify) && !isRefundAll(incomeNotify)) {
            TransLogExample refundExample = new TransLogExample();
            TransLogExample.Criteria criteria1 = refundExample.createCriteria()
                    .andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                    .andTransTypeEqualTo(TransType.REFUND.name())
                    .andResultIn(Arrays.asList(StatusEnum.INIT.name(), StatusEnum.UNKNOWN.name()));
            if (Boolean.TRUE.equals(transLogService.getCommonSwitch())) {
                criteria1.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            }
            List<TransLog> refundLogs = this.transLogService.selectTransLogsWithBlobs(refundExample);
            if (CollectionUtils.isNotEmpty(refundLogs)) {
                return refundLogs.stream().anyMatch(x -> {
                    String rsv1 = x.getRsv1();
                    try {
                        if (StringUtils.isBlank(rsv1)) {
                            IncomeNotify localNotify = JSONObject.parseObject(x.getRespInfo(), IncomeNotify.class);
                            rsv1 = localNotify.getExt();
                        }
                    } catch (Exception e) {
                        log.warn("退货转换respInfo异常", e);
                    }
                    JSONObject rsv1Json = JSON.parseObject(rsv1);
                    return TransType.REFUND_PART.name().equals(rsv1Json.getString(REFUNDTYPE));

                });
            }
        }

        List<Integer> stages = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

        TransLogExample example = new TransLogExample();
        TransLogExample.Criteria criteria = example.createCriteria()
                .andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                .andTransTypeIn(Arrays.asList(TransType.REFUND.name(), TransType.REPAY.name(),TransType.INCOME.name()))
                .andResultIn(Arrays.asList(StatusEnum.INIT.name(), StatusEnum.UNKNOWN.name()));
        if (Boolean.TRUE.equals(transLogService.getCommonSwitch())) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        List<TransLog> transLogs = this.transLogService.selectTransLogsWithBlobs(example);
        // 过滤部分退货
        List<TransLog> filterTransLogs = transLogs.stream().filter(transLog -> {

            String rsv1 = transLog.getRsv1();
            try {
                if (StringUtils.isBlank(rsv1)) {
                    IncomeNotify localNotify = JSONObject.parseObject(transLog.getRespInfo(), IncomeNotify.class);
                    rsv1 = localNotify.getExt();
                }
            } catch (Exception e) {
                log.warn("退货转换respInfo异常", e);
            }

            if (Objects.isNull(rsv1)) {
                return true;
            }

            JSONObject rsv1Json = JSON.parseObject(rsv1);
            return !TransType.REFUND_PART.name().equals(rsv1Json.getString(REFUNDTYPE));
        }).collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(filterTransLogs)) {
            for (TransLog transLog : filterTransLogs) {
                if (stages.stream().anyMatch(stage -> transLog.getBeginStage() <= stage && transLog.getEndStage() >= stage)) {
                    return true;
                }
            }
        }

        return false;

    }
    /**
     *  还款列表中可能存在既有结清的分期，也有未结清的分期，需要按期处理,在此不处理;
     */
    private boolean checkIsPartRepay(IncomeNotify incomeNotify) {
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        if (notifyPlans.size() == 1) {
            Integer stageNo = incomeNotify.getNotifyPlans().get(0).getStageNo();
            StagePlan plan = stagePlanService.getStagePlan(incomeNotify.getStageOrderNo(), stageNo);
            return checkIsTemporalRepayAdvance(plan, incomeNotify) || checkIsPartNotifyPlan(incomeNotify, notifyPlans.get(0));
        }
        return false;
    }

    /**
     * 当前订单是否被回购
     *
     * @param stageOrderNo 订单号
     * @param stageNos     期数
     * @return true：回购
     */
    private boolean checkIsCurrentStageOrderBuyBack(String stageOrderNo, List<Integer> stageNos) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, stageNos);
        // 1.已进行还款对账，那么还款对账打标后分期状态的isMargin字段的值为1，表明该笔订单已经被回购
        long marginCount = stagePlans.stream()
                .filter(stagePlan -> stagePlan.getIsMargin() != null && stagePlan.getIsMargin())
                .count();
        if (marginCount >= 1) {
            return true;
        }

        // 2.未进行还款对账，那么就判断当前订单未还分期中,最小的待还分期的repayDate+回购日是否在当前时间之前
        Integer buyBackDay = repayConfigs.getBuyBackPeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        buyBackDay = buyBackDay == null ? 50 : buyBackDay;
        List<StagePlan> allStagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        StagePlan firstStagePlan = allStagePlans.stream()
                .filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()))
                .min(Comparator.comparing(StagePlan::getStageNo))
                .orElse(null);
        if (Optional.ofNullable(firstStagePlan).isPresent()) {
            Date repayDate = firstStagePlan.getRepayDate();
            return new DateTime().isAfter(new DateTime(repayDate).plusDays(buyBackDay));
        }
        return false;
    }


    /**
     * 获取资方试算金额
     * @param stageOrderNo
     * @param stageNoList
     * @return
     */
    private Integer getRepayTrialAmount(String stageOrderNo,List<Integer> stageNoList){
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stageOrderNo);
        JSONObject repayTrialReq = new JSONObject();
        JSONObject dataJson = new JSONObject();
        dataJson.put("stageOrder", order);
        repayTrialReq.put("orderNo", order.getStageOrderNo());
        repayTrialReq.put("stageNoList", stageNoList);
        repayTrialReq.put("dataJson", dataJson);
        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.REPAY_TRIAL, JSON.toJSONString(repayTrialReq), RepayTrialResp.class);
        if (repayTrialResp == null ||  !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())){
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }
        return repayTrialResp.getTrialAmount().intValue();
    }

    /**
     * 核心入账前 判断是否是结清
     * @param incomeNotify
     * @param totalStage
     * @return
     */
    public boolean isSettleUpBeforeLoan(IncomeNotify incomeNotify, int totalStage) {
        Integer maxStage = Optional.ofNullable(incomeNotify.getNotifyPlans().stream()
                .max(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo)).get().getStageNo()).orElse(0);
        if (totalStage != maxStage){
            return false;
        }
        List<StagePlan> fundLendingPlan = stagePlanService.getPlansByOrderNoAndFundStatus(incomeNotify.getStageOrderNo(), StagePlanStatusEnum.LENDING.name());
        List<Integer> stageNos = fundLendingPlan.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
        List<RepayDetailLogWithBLOBs> repayDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(incomeNotify.getStageOrderNo(), stageNos);
        Integer repayTrialAmount = getRepayTrialAmount(incomeNotify.getStageOrderNo(), stageNos);
        Integer realRepayAmount  = repayDetailLogs.stream().map(RepayDetailLogWithBLOBs::getRealRepayAmount).reduce(0, Integer::sum);
        return repayTrialAmount <= realRepayAmount ;
    }
    /**
     * 判断是否部分还款
     *
     * @param incomeNotify
     * @return
     */
    public boolean checkIsPartNotifyPlan(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan) {
        List<RepayDetailLog> detailLogs = repayDetailLogService.queryRepayDetailLogByOrderNoAndStageNo(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());
        List<RepayDetailLogWithBLOBs> currentDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(notifyPlan.getStageOrderNo(), Arrays.asList(notifyPlan.getStageNo()), incomeNotify.getBizSerial());
        Integer repayTrialAmount = getRepayTrialAmount(notifyPlan.getStageOrderNo(), Arrays.asList(notifyPlan.getStageNo()));
        if (CollectionUtils.isNotEmpty(detailLogs)) {
            int repaidTotalAmount = 0;
            Optional<Integer> reduce = detailLogs.stream().map(RepayDetailLog::getRealRepayAmount).reduce(Math::addExact);
            if (reduce.isPresent()) {
                repaidTotalAmount = reduce.get();
            }
            if (repayTrialAmount > repaidTotalAmount && CollectionUtils.isNotEmpty(currentDetailLogs)) {
                RepayDetailLogWithBLOBs currentDetailLog = currentDetailLogs.get(0);
                currentDetailLog.setRsvTxt1(IncomeNotifyDetailResp.IncomeStatus.HOLD.name());
                repayDetailLogService.updateDetailLogByBizSerialAndStageNoAndOrderNo(currentDetailLog, incomeNotify.getBizSerial(), notifyPlan.getStageNo(), notifyPlan.getStageOrderNo());
                return true;
            }
        }
        return false;
    }
    /**
     * 校验是否是跨期还款
     * @param stagePlan
     * @param incomeNotify
     * @return
     */
    public boolean checkIsTemporalRepayAdvance(StagePlan stagePlan,IncomeNotify incomeNotify){
        if (!Objects.equals(1, stagePlan.getStageNo())) {
            StagePlan stagePlanByStage = stagePlanService.getStagePlanByStage(stagePlan.getStageOrderNo(), stagePlan.getStageNo() - 1);
            List<RepayDetailLogWithBLOBs> currentDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(stagePlan.getStageOrderNo(), Arrays.asList(stagePlan.getStageNo()), incomeNotify.getBizSerial());
            if (DateUtils.compareDate(new Date(), stagePlanByStage.getRepayDate()) <= 0) {
                log.warn("订单号:{},分期:{}, 属于跨期还款", stagePlan.getStageOrderNo(), stagePlan.getStageNo());
                if (CollectionUtils.isNotEmpty(currentDetailLogs)){
                    RepayDetailLogWithBLOBs currentDetailLog = currentDetailLogs.get(0);
                    currentDetailLog.setRsvTxt1(IncomeNotifyDetailResp.IncomeStatus.HOLD.name());
                    repayDetailLogService.updateDetailLogByBizSerialAndStageNoAndOrderNo(currentDetailLog, incomeNotify.getBizSerial(), stagePlan.getStageNo(), stagePlan.getStageOrderNo());
                }
                return true;
            }
        }
        return false;
    }


    /**
     * 校验是否结清 且 对资没有处理
     * @return
     */
    public boolean checkIsFundSettle(IncomeNotify incomeNotify,StageOrder order){
        JSONObject ext = JSON.parseObject(incomeNotify.getExt());
        if (!StagePlanStatus.PAY_OFF.name().equals(ext.getString("orderStatus"))){
            return false;
        }
        Integer totalStage = order.getTotalStage();
        List<Integer> stageNos = new ArrayList<>();
        for (int i = 1; i <= totalStage;i++){
            stageNos.add(i);
        }
        return stagePlanService.isStagePlanFundPayOff(incomeNotify.getStageOrderNo(),stageNos);
    }
}