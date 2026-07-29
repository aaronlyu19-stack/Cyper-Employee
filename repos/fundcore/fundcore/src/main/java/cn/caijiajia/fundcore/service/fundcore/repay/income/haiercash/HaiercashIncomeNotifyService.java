package cn.caijiajia.fundcore.service.fundcore.repay.income.haiercash;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify.NotifyPlan;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.BuybackTagEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNofityServiceImpl;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;
import static java.util.stream.Collectors.toList;

/**
 * Created by huangshimin on 2022-01-01.
 */
@Service
@SupportBank(value = BankEnum.HAIERCASH)
public class HaiercashIncomeNotifyService extends IncomeNofityServiceImpl {

    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;

    /**
     * 记录每一次入账明细
     *
     * @param incomeNotify
     * @param notifyPlan
     * @param order
     * @return
     */
    @Override
    public RepayDetailLogWithBLOBs buildRepayDetailLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {

        List<RepayDetailLog> repayDetailLogs =
                repayDetailLogService.queryDetailByOrderNoAndStageAndSerial(order.getStageOrderNo(), notifyPlan.getStageNo(), incomeNotify.getBizSerial());

        RepayDetailLogWithBLOBs repayDetailLog = null;
        if (CollectionUtils.isEmpty(repayDetailLogs)) {
            repayDetailLog = buildRepayDetailLogBo(incomeNotify, notifyPlan, order);
        }

        return repayDetailLog;
    }

    private RepayDetailLogWithBLOBs buildRepayDetailLogBo(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        RepayDetailLogWithBLOBs log = new RepayDetailLogWithBLOBs();
        log.setIncomeSerial(incomeNotify.getBizSerial());
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setStageNo(notifyPlan.getStageNo());
        log.setStagePlanNo(genStagePlanNo(notifyPlan.getStageOrderNo(), order.getTotalStage(), notifyPlan.getStageNo()));
        log.setRepayAmount(notifyPlan.getRealRepayAmount());
        log.setRealRepayAmount(notifyPlan.getRealRepayAmount());
        log.setPrinciple(notifyPlan.getPrinciple());
        log.setInterest(defaultInt(notifyPlan.getFee())); // 期应还利息
        log.setFee(defaultInt(notifyPlan.getInterest())); // 分期应还罚息
        log.setWarrantyFee(defaultInt(notifyPlan.getWarrantyFee())); // 分期应还保费
        log.setLateFee(defaultInt(notifyPlan.getLateFee())); // 分期剩余应还金额
        log.setMerchantFee(defaultInt(notifyPlan.getMerchantFee())); // 还款服务费
        log.setPrepaymentFee(defaultInt(notifyPlan.getPrepaymentFee())); // 还款提前结清手续费
        log.setFund(order.getFund());
        log.setAssetId(order.getAssetId());
        // 保存本次请求的分期信息
        log.setRsvTxt1(JSONObject.toJSONString(notifyPlan));
        log.setCreatedAt(incomeNotify.getRepaymentDate());
        return log;
    }

    private Integer defaultInt(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }

    /**
     * 获取订单期数编号
     *
     * @param stageOrderNo 订单号
     * @param totalStage   总期数
     * @param stageNo      当前期数
     * @return 当前订单期数编号
     */
    private String genStagePlanNo(String stageOrderNo, int totalStage, int stageNo) {
        return stageOrderNo +
                String.format("%02d", totalStage) +
                String.format("%02d", stageNo - 1);
    }

    @Override
    public List<TransLog> buildTransLog(IncomeNotify incomeNotify, StageOrder order) {
        return Lists.newArrayList();
    }

    @Override
    public void recordIncomeNotify(IncomeNotify incomeNotify) {

        List<Integer> integerList = incomeNotify.getNotifyPlans().stream().filter(plan -> StagePlanStatusEnum.PAY_OFF.name().equals(plan.getStatus())).map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(integerList)) {
            StagePlan updatePlan = new StagePlan();
            updatePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
            updatePlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
            stagePlanService.updatePlanByOrderNoAndStageNoList(updatePlan, incomeNotify.getStageOrderNo(), integerList);

            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());

            if (!Objects.equals(order.getHbStatus(), PAY_OFF.name()) && stagePlanService.isStagePlanHbPayOff(order.getStageOrderNo(), IntStream.range(1, order.getTotalStage() + 1).boxed().collect(toList()))) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }
    }

    @Override
    public void createIncomeNotifyAndRun(IncomeNotify incomeNotify) {
        List<Integer> integerList;
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        if (Objects.equals(order.getAssetId(), "HAIERCASH_ZHXZD")) {
            integerList  = incomeNotify.getNotifyPlans().stream().filter(this::filterPriIntPayOffPlan).map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        } else {
            integerList  = incomeNotify.getNotifyPlans().stream().filter(plan -> StagePlanStatusEnum.PAY_OFF.name().equals(plan.getStatus())).map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(integerList)) {
            return;
        }

        List<StagePlan> stagePlanList = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), integerList);
        Date now = new Date();
        Integer integer = configs.getFundcoreRepayGracePeriod().get(incomeNotify.getBank());

        List<StagePlan> stagePlanListBenefit = stagePlanList.stream().filter(plan -> now.before(DateUtils.addDay(plan.getRepayDate(), integer))
                && !Objects.equals(BuybackTagEnum.BUYBACK.name(), plan.getFundPreStatus())
                && !Objects.equals(plan.getFundStatus(), StagePlanStatusEnum.PAY_OFF.name())).collect(Collectors.toList());

        // 查处还款时间在最后宽限期之后的或者已回购的订单
        List<StagePlan> stagePlanListCompensatory = stagePlanList.stream().filter(plan -> !now.before(DateUtils.addDay(plan.getRepayDate(), integer)) || BuybackTagEnum.BUYBACK.name().equals(plan.getFundPreStatus())).collect(Collectors.toList());

        // 这边是正常分润的分期
        if (CollectionUtils.isNotEmpty(stagePlanListBenefit)) {
            List<Integer> integerListBenefit = Lists.transform(stagePlanListBenefit, StagePlan::getStageNo);
            if (Objects.equals(order.getAssetId(), "HAIERCASH_ZHXZD") && integerListBenefit.size() > 1) {
                if (!Collections.max(integerListBenefit).equals(order.getTotalStage())) {
                    Map<Integer, StagePlan> stagePlanMap = stagePlanListBenefit.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));
                    integerListBenefit.forEach(i -> {
                        StagePlan stagePlan = stagePlanMap.get(i);
                        String bizSerial = new StringBuilder(incomeNotify.getStageOrderNo()).append("_").append(i).append("_").append(i).append("_repay").toString();
                        builder(Lists.newArrayList(stagePlan), incomeNotify, Lists.newArrayList(i), Maps.newHashMap(), bizSerial, TransType.REPAY.toString());
                    });
                    incomeNotify.getNotifyPlans().removeIf(plan -> integerListBenefit.contains(plan.getStageNo()));
                }
            }

            if (CollectionUtils.isNotEmpty(incomeNotify.getNotifyPlans())) {
                String bizSerial = new StringBuilder(incomeNotify.getStageOrderNo()).append("_").append(Collections.min(integerList)).append("_").append(Collections.max(integerList)).append("_repay").toString();
                builder(stagePlanListBenefit, incomeNotify, integerListBenefit, Maps.newHashMap(), bizSerial, TransType.REPAY.toString());
            }

        }

        // 这边是代偿后推送资方还款数据的逻辑
        if (CollectionUtils.isNotEmpty(stagePlanListCompensatory)) {
            // 按照分期排序后按次推送
            List<Integer> integerListCompensatory = stagePlanListCompensatory.stream().sorted(Comparator.comparingInt(StagePlan::getStageNo)).map(StagePlan::getStageNo).collect(Collectors.toList());


            String bizSerial = UUID.randomUUID().toString();
            HashMap<String, Object> map = new HashMap<String, Object>();
            map.put("repayType", "Compensatory");

            builder(stagePlanListCompensatory, incomeNotify, integerListCompensatory, map, bizSerial, TransType.DEBT_REPAY.toString());
        }
    }

    private void builder(List<StagePlan> stagePlanList, IncomeNotify incomeNotify, List<Integer> integerList, HashMap<String, Object> newHashMap, String bizSerial, String transType) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());

        String bsKey = repayConfigs.getRepayBizkey().get(order.getFund() + "." + "CUSTOM.REPAY.INCOME.NOTIFY");

        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        for (IncomeNotify.NotifyPlan plan : incomeNotify.getNotifyPlans()) {
            RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder()
                    .stageOrderNo(order.getStageOrderNo())
                    .totalStage(order.getTotalStage())
                    .stage(plan.getStageNo())
                    .build();
            stagePlans.add(stagePlanBo);
        }

        Integer repayTotal = stagePlanList.stream().mapToInt(StagePlan::getTotalAmount).sum();

        Integer amount = incomeNotify.getNotifyPlans().stream().mapToInt(NotifyPlan::getTotalAmount).sum();

        boolean online = Optional.ofNullable(incomeNotify.getExt()).map(json -> {
            JSONObject jsonObject = JSONObject.parseObject(json);
            //不传默认线上还款
            return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online") && (jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare")));
        }).orElse(Boolean.TRUE);


        JSONObject dataJson = new JSONObject();
        if (transType.equals(TransType.DEBT_REPAY.toString())) {
            dataJson.put(DecisionInputConstant.FACT_REPAY_CHECK, TransType.DEBT_REPAY.toString());
        }

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial).bank(order.getFund()).assetId(order.getAssetId()).bizSupport(BizSupportEnum.REPAY)
                .repayReq(RepayReq.builder()
                        .orderNo(order.getStageOrderNo())
                        .uid(order.getUid())
                        .bizSerial(bizSerial)
                        .repayTotal(repayTotal)
                        .stagePlans(stagePlans)
                        .cardNo(StringUtils.isNotBlank(incomeNotify.getCardNo()) ? incomeNotify.getCardNo() : order.getLendCardNo())
                        .build())
                .dataJson(dataJson)
                .stageNoList(integerList)
                .loanNo(order.getLoanReceiptNo())
                .uid(order.getUid())
                .orderNo(order.getStageOrderNo())
                .settle(Collections.max(integerList).equals(order.getTotalStage()))
                .deductChannel(incomeNotify.getDeductChannel())
                .online(online)
                .amount(amount)
                .build();

        TransLog repayLog = new TransLog();
        repayLog.setTransSerial(bizSerial);
        repayLog.setBizSerial(bizSerial);
        repayLog.setUid(order.getUid());
        repayLog.setStageOrderNo(order.getStageOrderNo());
        repayLog.setBeginStage(Collections.min(integerList));
        repayLog.setEndStage(Collections.max(integerList));
        repayLog.setTransType(transType);
        if (TransType.DEBT_REPAY.toString().equals(transType)) {
            repayLog.setSubTransType(transType);
        } else {
            repayLog.setSubTransType(online ? transType : order.getFund() + "_" + TransType.OFFLINE_REPAY.toString());
        }
        repayLog.setResult(TransResultStatus.UNKNOWN.toString());
        repayLog.setBank(order.getFund());
        repayLog.setAssetId(order.getAssetId());
        repayLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLogService.insertSelective(repayLog);
        bizFlowFactory.createBizFlow(bsKey, bizSerial, newHashMap, bo);
    }

    /**
     * 过滤本息结清的分期
     *
     */
    private boolean filterPriIntPayOffPlan(IncomeNotify.NotifyPlan notifyPlan) {
        return notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0
                || notifyPlan.getFeeFree() > 0);
    }

}
