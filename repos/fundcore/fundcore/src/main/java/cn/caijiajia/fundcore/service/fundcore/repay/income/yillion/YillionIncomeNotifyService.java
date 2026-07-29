package cn.caijiajia.fundcore.service.fundcore.repay.income.yillion;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.Tuple;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.SplitAmountConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.LoanIncomeInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.DefaultIncomeNotifyService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.impl.RepaySplitAccountByStagePlanService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.toMap;

/**
 * 用于亿联接收入账通知，分账的金额
 * <p>
 * Created by huangshimin on 2021-12-14.
 */
@Service
//@SupportBank(value = BankEnum.YILLION,supportBanks = BankEnum.YLYXBANK)
public class YillionIncomeNotifyService extends DefaultIncomeNotifyService {

    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;
    @Autowired
    private RepaySplitAccountByStagePlanService repaySplitAccountByStagePlanService;
    @Autowired
    private IncomeNotifyPersonalizedServiceFactory personalizedServiceFactory;

    private static final String SPLIT_FLAG = "#";


    @Override
    public List<TransLog> buildTransLog(IncomeNotify incomeNotify, StageOrder order) {
        List<TransLog> transLogs = new ArrayList<>();
        boolean online = Optional.ofNullable(incomeNotify.getExt()).map(json -> {
            JSONObject jsonObject = JSONObject.parseObject(json);
            //不传默认线上还款
            return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online") && (jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare")));
        }).orElse(Boolean.TRUE);
        if (!online) {
            String transLogId = incomeNotify.getBizSerial();
            List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
            Map<String, List<Tuple<String, IncomeNotify.NotifyPlan>>> orderMap = notifyPlans.stream()
                    .map(notifyPlan -> {
                        Tuple<String, IncomeNotify.NotifyPlan> tuple = new Tuple(
                                notifyPlan.getStageOrderNo() + SPLIT_FLAG + notifyPlan.getStageNo()
                                , notifyPlan);
                        return tuple;
                    }).collect(groupingBy(Tuple::getLeft));
            // 根据订单号插入transLog
            AtomicInteger seqNo = new AtomicInteger(0);
            transLogs.addAll(orderMap.entrySet().stream()
                    .map(entry -> {
                        String orderNo = entry.getKey();
                        Integer amount = entry.getValue().stream()
                                .map(tuple -> tuple.getRight())
                                .map(repayDetail -> repayDetail.getRealRepayAmount())
                                .reduce(Math::addExact)
                                .orElseThrow(() -> new CjjClientException(ErrorResponse.NOT_FOUND_STAGE_ORDER_CODE, "还款金额计算失败"));
                        List<String> orderNoAndStage = Splitter.on(SPLIT_FLAG).splitToList(orderNo);
                        TransLog transLog = new TransLog();
                        String transSerial = transLogId + "_" + seqNo.getAndIncrement();
                        if (transLogService.selectByPrimaryKey(transSerial) != null) {
                            transSerial = transLogId + "_" + seqNo.getAndIncrement();
                        }
                        transLog.setTransSerial(transSerial);
                        transLog.setBizSerial(transSerial);
                        transLog.setUid(incomeNotify.getUid());
                        transLog.setStageOrderNo(orderNoAndStage.get(0));
                        transLog.setTransType(TransType.REPAY.name());
                        transLog.setSubTransType(incomeNotify.getBank() + "_" + TranType.OFFLINE_REPAY.toString());
                        transLog.setSerialNo(transLogId);
                        transLog.setAmount(amount);
                        transLog.setDeductChannel(incomeNotify.getBank());
                        transLog.setBeginStage(Integer.valueOf(orderNoAndStage.get(1)));
                        transLog.setEndStage(Integer.valueOf(orderNoAndStage.get(1)));
                        transLog.setMerchDate(new Date());
                        transLog.setResult(TransResultStatus.SUCCESS.name());
                        transLog.setBank(incomeNotify.getBank());
                        if (transLogService.findTransLogByBizSerial(transSerial) == TransLogService.EMPTY) {
                            return transLog;
                        }
                        return null;
                    }).collect(Collectors.toList()));
        } else {
            TransLog log = transLogService.selectRepayTransLogBySerialNo(incomeNotify.getBizSerial());
            if (log == null) {
                List<Integer> stageNos = Lists.transform(incomeNotify.getNotifyPlans(), IncomeNotify.NotifyPlan::getStageNo);
                TransLog newTransLog = new TransLog();
                newTransLog.setTransSerial(incomeNotify.getBizSerial());
                newTransLog.setBizSerial(incomeNotify.getBizSerial());
                newTransLog.setUid(order.getUid());
                newTransLog.setStageOrderNo(order.getStageOrderNo());
                newTransLog.setTransType(TransType.REPAY.name());
                newTransLog.setSubTransType(TransType.REPAY.name());
                newTransLog.setSerialNo(incomeNotify.getBizSerial());
                newTransLog.setAmount(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum());
                newTransLog.setDeductChannel(incomeNotify.getDeductChannel());
                newTransLog.setBeginStage(Collections.min(stageNos));
                newTransLog.setEndStage(Collections.max(stageNos));
                newTransLog.setMerchDate(incomeNotify.getRepaymentDate());
                newTransLog.setResult(TransResultStatus.SUCCESS.name());
                newTransLog.setBank(order.getFund());
                transLogs.add(newTransLog);
            }
        }
        return transLogs;
    }

    @Override
    public void createIncomeNotifyAndRun(IncomeNotify incomeNotify) {

    }

    @Override
    public void recordIncomeNotify(IncomeNotify incomeNotify) {
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List<Integer> payOffPlanNoList = notifyPlans.stream().filter(notifyPlan -> StagePlanStatusEnum.PAY_OFF.name().equals(notifyPlan.getStatus())).map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

        if (CollectionUtils.isEmpty(payOffPlanNoList)) {
            return;
        }

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());


        if (CollectionUtils.isNotEmpty(payOffPlanNoList)) {
            StagePlan payOffLocalPlan = new StagePlan();
            payOffLocalPlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
            payOffLocalPlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
            stagePlanService.updatePlanByOrderNoAndStageNoList(payOffLocalPlan, incomeNotify.getStageOrderNo(), payOffPlanNoList);
            if (Collections.max(payOffPlanNoList).equals(order.getTotalStage())) {
                StageOrder updateOrder = new StageOrder();
                updateOrder.setId(order.getId());
                updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.name());
                updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
                stageOrderService.updateByPrimaryKeySelective(updateOrder);
            }
        }

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), payOffPlanNoList);

        stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
        notifyPlans.sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
        Integer minStageNo = Collections.min(payOffPlanNoList);
        Integer maxStageNo = Collections.max(payOffPlanNoList);
        Map<Integer, StagePlan> stagePlanMap = stagePlans.stream().collect(toMap(StagePlan::getStageNo, stagePlan -> stagePlan));

        List<RepayReq.StagePlanBo> stagePlanBos = new ArrayList<>(payOffPlanNoList.size());
        payOffPlanNoList.forEach(stageNo -> {
            stagePlanBos.add(RepayReq.StagePlanBo.builder()
                    .stage(stageNo)
                    .build());
        });
        RepayReq repayReq = RepayReq.builder()
                .bank(order.getFund())
                .orderNo(order.getStageOrderNo())
                .uid(order.getUid())
                .cardNo(incomeNotify.getCardNo() == null ? order.getLendCardNo() : incomeNotify.getCardNo())
                .stagePlans(stagePlanBos)
                .build();

        List<Integer> splitAccountAmount = repaySplitAccountByStagePlanService.repaySplitAmount(repayReq);

        Integer bankAmount = CollectionUtils.isEmpty(splitAccountAmount) ? null : splitAccountAmount.get(0);

        // 线下还款核算不会调用试算接口，需要这里我们自己处理下试算
        boolean online = Optional.ofNullable(incomeNotify.getExt()).map(json -> {
            JSONObject jsonObject = JSONObject.parseObject(json);
            //不传默认线上还款
            return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online") && (jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare")));
        }).orElse(Boolean.TRUE);

        if (notifyPlans.size() == 1) {
            JSONObject jsonObject = new JSONObject();
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setId(stagePlans.get(0).getId());
            jsonObject.put(SplitAmountConstant.BANK_AMOUNT, bankAmount);
            jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, "0");
            updateStagePlan.setExtraParam(jsonObject.toJSONString());
            stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            createYillionRepayNotifyFlow(online, order, incomeNotify, payOffPlanNoList, false, repayReq);
        } else // 如果等于最大其次，认为是结清。判断线上线下，进行入账金额的落值
            if (maxStageNo.equals(stagePlans.get(0).getTotalStage())) {
                JSONObject jsonObject = new JSONObject();
                StagePlan subStagePlan = online ? stagePlanMap.get(minStageNo) : stagePlanMap.get(maxStageNo);
                StagePlan subAccountPlan = new StagePlan();
                subAccountPlan.setId(subStagePlan.getId());
                jsonObject.put(SplitAmountConstant.BANK_AMOUNT, bankAmount);
                jsonObject.put(SplitAmountConstant.SHUHE_AMOUNT, "0");
                subAccountPlan.setExtraParam(jsonObject.toJSONString());
                stagePlanService.updateByPrimaryKeySelective(subAccountPlan);
                createYillionRepayNotifyFlow(online, order, incomeNotify, payOffPlanNoList, true, repayReq);
            } else {
                createYillionRepayNotifyFlow(online, order, incomeNotify, payOffPlanNoList, false, repayReq);
            }
    }

    private void createYillionRepayNotifyFlow(boolean online, StageOrder order, IncomeNotify incomeNotify, List<Integer> stageNos, boolean settle, RepayReq repayReq) {

        // 如果是结清的话，推一条记录
        if (settle) {
            int repayAmount = incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum();
            createNotifyBizFlow(online, order, stageNos, repayReq, repayAmount);
        } else {
            incomeNotify.getNotifyPlans().forEach(plan -> {
                List<LoanIncomeInfoLog> loanIncomeInfoLogs = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNo(plan.getStageOrderNo(), plan.getStageNo());
                int realRepayAmount = loanIncomeInfoLogs.stream().mapToInt(LoanIncomeInfoLog::getAmount).sum();
                createNotifyBizFlow(online, order, Lists.newArrayList(plan.getStageNo()), repayReq, realRepayAmount);
            });
        }


    }

    private void createNotifyBizFlow(boolean online, StageOrder order, List<Integer> stageNos, RepayReq repayReq, int repayAmount) {
        /*String bizSerial = UUID.randomUUID().toString();
        JSONObject dataJson = new JSONObject();
        bizFlowFactory.createBizFlow("yillion_repay_notify",
                bizSerial,
                Maps.newHashMap(),
                RepayTransBo.builder()
                        .uid(order.getUid())
                        .bizSerial(bizSerial)
                        .dataJson(dataJson)
                        .repayResult(RepayResult.builder().repayAmount(Long.valueOf(repayAmount)).build())
                        .bank(order.getFund())
                        .orderNo(order.getStageOrderNo())
                        .loanNo(order.getLoanReceiptNo())
                        .online(online)
                        .repayReq(repayReq)
                        .stageNoList(stageNos)
                        .settle(StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus()))
                        .build());*/
    }
    @Override
    public RepayDetailLogWithBLOBs buildRepayDetailLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        RepayDetailLogWithBLOBs log = new RepayDetailLogWithBLOBs();
        log.setIncomeSerial(incomeNotify.getBizSerial());
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setStageNo(notifyPlan.getStageNo());
        log.setStagePlanNo(genStagePlanNo(notifyPlan.getStageOrderNo(), order.getTotalStage(), notifyPlan.getStageNo()));
        log.setRepayAmount(notifyPlan.getRealRepayAmount());
        log.setRealRepayAmount(notifyPlan.getRealRepayAmount());
        log.setPrinciple(notifyPlan.getPrinciple());
        log.setInterest(notifyPlan.getFee()); // 期应还利息
        log.setFee(notifyPlan.getInterest()); // 分期应还罚息
        log.setWarrantyFee(notifyPlan.getWarrantyFee()); // 分期应还保费
        log.setLateFee(notifyPlan.getLateFee()); // 分期剩余应还金额
        log.setMerchantFee(notifyPlan.getMerchantFee()); // 还款服务费
        log.setPrepaymentFee(notifyPlan.getPrepaymentFee()); // 还款提前结清手续费
        log.setFund(order.getFund());
        log.setAssetId(order.getAssetId());
        // 保存本次请求的分期信息
        log.setRsvTxt1(JSONObject.toJSONString(notifyPlan));
        log.setRsvFee1(personalizedServiceFactory.queryFundSettleTrialAmount(incomeNotify, notifyPlan, order));
        log.setRsvTxt2(personalizedServiceFactory.queryFundRepayInfo(incomeNotify, notifyPlan, order));
        return log;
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
}
