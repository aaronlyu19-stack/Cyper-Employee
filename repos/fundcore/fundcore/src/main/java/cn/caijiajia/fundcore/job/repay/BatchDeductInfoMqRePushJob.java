package cn.caijiajia.fundcore.job.repay;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanSnapshotBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.clearing.ClearingChangeSceneEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.job.base.FundcoreJobExecutor;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanSnapshotService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.schedulerplus.client.JobInfo;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.IntStream;

import static cn.caijiajia.loanutil.enums.BankEnum.XYXJ;
import static java.util.stream.Collectors.toList;

/**
 * 还款消息补发job
 *
 * @author liuchenglong
 * @date 2022/11/02/14:08
 */
@Slf4j
@JobInfo(jobName = "batchDeductInfoMqRePushJob")
public class BatchDeductInfoMqRePushJob extends FundcoreJobExecutor {

    @Autowired
    private BankDockingProducer bankDockingProducer;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayPlanSnapshotService repayPlanSnapshotService;

    @Override
    protected void executeInternal(String externalData) {
        String[] split = externalData.split(",");
        for (String bizSerial : split) {
            buildRepayMq(bizSerial);
        }

    }

    public void buildRepayMq(String bizSerial) {
        RepayApplySubmitReq repayApplySubmitReq;

        TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(bizSerial);
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        repayApplySubmitReq = buildSubmitReq(transLog, stageOrder);

        log.info("repayMqRepushJob repayApplySubmitReq:{}", JSON.toJSONString(repayApplySubmitReq));
        bankDockingProducer.sendBatchDeductNotify(repayApplySubmitReq);
    }

    private RepayApplySubmitReq buildSubmitReq(TransLog transLog, StageOrder stageOrder) {
        //bizSerial
        String bizSerial = UUID.randomUUID().toString();

        List<RepayPlanItemBo> repayPlanItemBos = buildItemBoByTransLog(transLog, stageOrder);
        RepayApplySubmitReq req = RepayApplySubmitReq.builder()
                .uid(stageOrder.getUid())
                .bizSerial(bizSerial)
                .repayAmount(transLog.getAmount())
                .repayType(RepayType.BY_STAGE_PLAN)
                .payItemList(Lists.newArrayList(RepayApplySubmitReq.PayItem.builder()
                        .payInstrumentNo(transLog.getBizSerial())
                        .payType(convertPayType(stageOrder.getFund()))
                        .payAmount(transLog.getAmount().intValue())
                        .build()))
                .stagePlanItemList(buildStagePlanItemList(stageOrder, repayPlanItemBos))
                .repayWay(RepayWay.AUTO_DEDUCT)
                .extInfoMap(buildRepayInfoMap(stageOrder, transLog, repayPlanItemBos))
                .requestSource(stageOrder.getFund() + "CHANNEL")
                .build();
        log.info("批扣通知调用repayEngine.repayApply请求参数：{}", JSONObject.toJSONString(req));
        return req;
    }

    private List<RepayPlanItemBo> buildItemBoByTransLog(TransLog transLog, StageOrder stageOrder) {
        List<Integer> stageNoList = IntStream.range(transLog.getBeginStage(), transLog.getEndStage() + 1)
                .boxed().collect(toList());
        List<RepayPlanItemBo> result = new ArrayList<>();
        for (Integer stageNo : stageNoList) {
            List<RepayPlanSnapshotBo> repayPlanSnapshotBos = repayPlanSnapshotService.listByOrderNo(stageOrder.getStageOrderNo(), stageNo, stageOrder.getFund());
            List<RepayPlanSnapshotBo> fileSnapshotList = repayPlanSnapshotBos.stream().filter(v -> {
                boolean eqScene = ClearingChangeSceneEnum.SETTLEMENT.name().equals(v.getScene());
                boolean eqActualDate = DateUtils.dateToString(transLog.getMerchDate(), DateStyle.YYYY_MM_DD).equals(v.getLastActualRepaidDate());
                return eqScene && eqActualDate;
            }).sorted(Comparator.comparing(RepayPlanSnapshotBo::getVersion).reversed()).collect(toList());
            if (fileSnapshotList.size() == 0) {
                throw new RuntimeException("未查询到对应还款计划");
            }

            RepayPlanItemBo itemBo = new RepayPlanItemBo();
            RepayPlanSnapshotBo repayPlanSnapshotBo = fileSnapshotList.get(0);
            RepayPlanSnapshotBo firstSnapshot = fileSnapshotList.get(fileSnapshotList.size() - 1);
            BeanUtils.copyProperties(repayPlanSnapshotBo, itemBo);
            itemBo.setActualRepaidPrincipal(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidPrincipal(), firstSnapshot.getPreActualRepaidPrincipal()));
            itemBo.setActualRepaidInterest(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidInterest(), firstSnapshot.getPreActualRepaidInterest()));
            itemBo.setActualRepaidPenalty(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidPenalty(), firstSnapshot.getPreActualRepaidPenalty()));
            itemBo.setActualRepaidCharge(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidCharge(), firstSnapshot.getPreActualRepaidCharge()));
            itemBo.setActualRepaidBreachOverdue(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidBreachOverdue(), firstSnapshot.getPreActualRepaidBreachOverdue()));
            itemBo.setActualRepaidBreachEarlySettle(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidBreachEarlySettle(), firstSnapshot.getPreActualRepaidBreachEarlySettle()));
            itemBo.setActualRepaidFee(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidFee(), firstSnapshot.getPreActualRepaidFee()));
            itemBo.setActualRepaidTotalAmount(IntegerMathUtil.minus(repayPlanSnapshotBo.getActualRepaidTotalAmount(), firstSnapshot.getPreActualRepaidTotalAmount()));
            result.add(itemBo);


        }

        return result;
    }


    public List<RepayApplySubmitReq.StagePlanItem> buildStagePlanItemList(StageOrder stageOrder, List<RepayPlanItemBo> repayPlanItemBos) {
        List<RepayApplySubmitReq.StagePlanItem> stagePlanItems = new ArrayList<>();
        for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBos) {
            stagePlanItems.add(RepayApplySubmitReq.StagePlanItem.builder()
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .orderNo(stageOrder.getStageOrderNo())
                    .amount(repayPlanItemBo.getActualRepaidTotalAmount())
                    .stageNo(repayPlanItemBo.getStageNo())
                    .stagePlanNo(repayPlanItemBo.getStagePlanNo())
                    .build());
        }
        return stagePlanItems;
    }

    public Map<String, String> buildRepayInfoMap(StageOrder stageOrder, TransLog transLog, List<RepayPlanItemBo> repayPlanItemBos) {

        Map<String, String> extInfoMap = new HashMap<>(16);
        List<StagePlanRepayComponent> components = new ArrayList<>();
        for (RepayPlanItemBo plan : repayPlanItemBos) {
            //应还成分取本地还款计划
            RepayComponentInfo principal = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.PRINCIPAL)
                    .repayAmount(plan.getActualRepaidPrincipal())
                    .totalAmount(checkOrDefault(plan.getDuePrincipal()))
                    .build();
            RepayComponentInfo fee = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.FEE)
                    .repayAmount(plan.getActualRepaidInterest())
                    .totalAmount(checkOrDefault(plan.getDueInterest()))
                    .build();
            RepayComponentInfo interest = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.INTEREST)
                    .repayAmount(plan.getActualRepaidPenalty())
                    .totalAmount(checkOrDefault(plan.getDuePenalty()))
                    .build();
            RepayComponentInfo compoundInterest = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.COMPOUND_INTEREST)
                    .repayAmount(0)
                    .totalAmount(0)
                    .build();
            RepayComponentInfo warrantyFee = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.WARRANTY_FEE)
                    .repayAmount(checkOrDefault(plan.getActualRepaidCharge()))
                    .totalAmount(checkOrDefault(plan.getDueCharge()))
                    .build();
            RepayComponentInfo earlySettel = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.EARLY_SETTLE_FEE)
                    .repayAmount(plan.getActualRepaidBreachEarlySettle())
                    .totalAmount(checkOrDefault(plan.getDueBreachEarlySettle()))
                    .build();

            RepayComponentInfo amount = RepayComponentInfo.builder()
                    .componentsEnum(ComponentsEnum.AMOUNT)
                    .repayAmount(plan.getActualRepaidTotalAmount())
                    .totalAmount(checkOrDefault(plan.getDueTotalAmount()))
                    .build();
            components.add(StagePlanRepayComponent.builder()
                    .stageNo(plan.getStageNo())
                    .stageOrderNo(stageOrder.getStageOrderNo())
                    .repayComponentInfoList(Lists.newArrayList(principal, fee, interest, compoundInterest, warrantyFee, earlySettel, amount))
                    .build());
        }

        extInfoMap.put("stagePlanComponentList", JSONObject.toJSONString(components));
        if (transLog.getMerchDate() != null) {
            extInfoMap.put("dockingIncomeDate", DateUtils.dateToString(transLog.getMerchDate(), "yyyy-MM-dd HH:mm:ss"));
        }
        if (Objects.equals(stageOrder.getFund(), XYXJ.name())) {
            extInfoMap.put("trialMode", "RECHARGE_TRIAL");
        }
        return extInfoMap;
    }

    private PayType convertPayType(String bank) {
        switch (BankEnum.valueOf(bank)) {
            case ZYXFBANK:
            case ZYXJBANK:
            case ZYXFBANKV4:
                return PayType.ZHONGYUAN_PAY;
            case XYXJ:
                return PayType.XYXJ_PAY;
            case XWBANK:
                return PayType.XWBANK_PAY;
            default:
                return convertCommPayType(bank);
        }

    }

    protected static Integer checkOrDefault(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }

    private PayType convertCommPayType(String bank) {
        if (!repayConfigs.getStandardBatchDeductNotifyBanks().contains(bank)) {
            return null;
        }
        String commPayType = "%s_PAY";
        PayType[] values = PayType.values();
        for (PayType payType : values) {
            if (payType.name().equals(String.format(commPayType, bank))) {
                return payType;
            }
        }
        return null;
    }


}
