package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.wxqzc;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.RepayReconService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Slf4j
@Service
public class WxqzcRepayReconService extends RepayReconService {

    private static final String REPAY_MODE = "repayMode";
    private static final String REPAY_MODE_SETTLEMENT_IN_ADVANCE = "S";
    private static final String REPAY_MODE_AGENT_REPAYMENT = "E";
    private static final String DATE_START_FLAG = "start";
    private static final String RECON_DIFF_HBSTATUS = "hbStatus";
    private static final String RECON_DIFF_BANKSTATUS = "bankStatus";
    private static final String RECON_DIFF_HBAMOUNT = "hbAmount";
    private static final String RECON_DIFF_BANKAMOUNT = "bankAmount";

    @Override
    protected BankEnum getBank() {
        return BankEnum.WXQZC;
    }

    @Override
    public void reconciliation(List<JSONObject> list, Date orderDate) {
        super.reconciliation(list, orderDate);
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject jsonObj = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrder stageOrder = getStageOrder(jsonObj.getString(ReconConstants.TRANS_ID));

        if (Objects.isNull(stageOrder)) {
            log.warn("[维信轻资产]还款对账，未找到[stageOrder]记录. loanReceiptNo: {}",
                    jsonObj.getString(ReconConstants.TRANS_ID));
            return Boolean.TRUE;
        }

        return isHbDropped(map, reconCounts, stageOrder);
    }

    private boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts, StageOrder stageOrder) {
        JSONObject jsonObj = (JSONObject) map.get(ReconConstants.BANK_DATA);
        Optional<TransLog> transLogOptional = getMatchedTransLog(jsonObj, stageOrder);

        if (!transLogOptional.isPresent()) {
            log.warn("[维信轻资产]还款对账，未找到[transLog]记录. stageOrderNo: {}, loanReceiptNo: {}",
                    stageOrder.getStageOrderNo(), jsonObj.getString(ReconConstants.TRANS_ID));
            if (TransResultStatus.SUCCESS.name().equals(jsonObj.getString(ReconConstants.TRANS_STATUS))) {
                map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT.name());
                reconCounts.getHbRepaySingleOutCount().getAndIncrement();
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd(jsonObj.getLongValue(ReconConstants.TRANS_AMT));
                return Boolean.TRUE;
            }
            return Boolean.TRUE;
        }

        return processHbNotDropped(map, reconCounts, stageOrder, transLogOptional.get());
    }

    private boolean processHbNotDropped(Map<String, Object> map, ReconCounts reconCounts, StageOrder stageOrder,
                                        TransLog transLog) {
        JSONObject jsonObj = (JSONObject) map.get(ReconConstants.BANK_DATA);
        map.put(ReconConstants.TRANS_LOG_LIST, transLog);
        reconCounts.getHbRepayCount().getAndIncrement();
        log.info("[维信轻资产]还款对账, 匹配的[transLog]记录: {}, stageOrderNo: {}, loanReceiptNo: {}",
                JSON.toJSONString(transLog), stageOrder.getStageOrderNo(),
                jsonObj.getString(ReconConstants.TRANS_ID));

        if (TransResultStatus.SUCCESS.name().equals(transLog.getResult())
                && Objects.nonNull(transLog.getAmount())) {
            reconCounts.getHbRepayAmt().getAndAdd((long) transLog.getAmount());
        }

        if (TransResultStatus.SUCCESS.name().equals(jsonObj.getString(ReconConstants.TRANS_STATUS))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd(jsonObj.getLongValue(ReconConstants.TRANS_AMT));
            //如果还款流程中有更新，可去掉此步骤
            updateStagePlan(transLog, jsonObj);
        }
        return Boolean.FALSE;
    }

    @Override
    protected boolean compareRepay(Map<String, Object> map) {
        JSONObject jsonObj = (JSONObject) map.get(ReconConstants.BANK_DATA);
        TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);
        boolean reconResult = jsonObj.getString(ReconConstants.TRANS_STATUS).equals(transLog.getResult())
                || TransResultStatus.UNKNOWN.name().equals(transLog.getResult());

        if (!reconResult) {
            addReconDifferent(map, jsonObj, transLog, ReconDifType.STATUS_DIF);
            return false;
        }

        if (!TransResultStatus.FAILED.name().equals(jsonObj.getString(ReconConstants.TRANS_STATUS))) {
            reconResult = Objects.equals(jsonObj.getInteger(ReconConstants.TRANS_AMT), transLog.getAmount());
        }

        if (!reconResult) {
            addReconDifferent(map, jsonObj, transLog, ReconDifType.AMOUNT_DIF);
        } else {
            map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.name());
        }

        return reconResult;
    }

    private void addReconDifferent(Map<String, Object> map, JSONObject jsonObj, TransLog transLog,
                                   ReconDifType reconDifType) {
        map.put(ReconConstants.RECON_DIF_TYPE, reconDifType);
        map.put(ReconConstants.DIF_DATA, differentData(jsonObj, transLog));
        map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.name());
    }

    @Override
    protected String differentData(JSONObject jsonObj, TransLog transLog) {
        JSONObject json = new JSONObject();
        Integer totalAmount = null;

        if (Objects.nonNull(transLog)) {
            totalAmount = transLog.getAmount();
        }

        if (Objects.isNull(totalAmount) || !jsonObj.getInteger(ReconConstants.TRANS_AMT).equals(totalAmount)) {
            json.put(RECON_DIFF_HBAMOUNT, totalAmount);
            json.put(RECON_DIFF_BANKAMOUNT, jsonObj.getInteger(ReconConstants.TRANS_AMT));
        }

        if (!jsonObj.getString(ReconConstants.TRANS_STATUS).equals(transLog.getResult())) {
            json.put(RECON_DIFF_HBSTATUS, transLog.getResult());
            json.put(RECON_DIFF_BANKSTATUS, jsonObj.getString(ReconConstants.TRANS_STATUS));
            return json.toJSONString();
        } else {
            return json.toJSONString();
        }
    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        TransLogExample transLogExample = buildTransLogExample(orderDate);
        List<String> repaySubTransTypeList = getRepaySubTransTypeList();

        if (!CollectionUtils.isEmpty(repaySubTransTypeList)) {
            transLogExample.createCriteria().andSubTransTypeIn(repaySubTransTypeList);
        }

        List<TransLog> transLogList = transLogMapper.selectByExample(transLogExample);
        if (!CollectionUtils.isEmpty(transLogList)) {
            transLogList.forEach(transLog -> {
                reconCounts.getBankRepaySingleOutCount().getAndIncrement();
                reconCounts.getHbRepayCount().getAndIncrement();
                reconCounts.getHbRepayAmt().getAndAdd(transLog.getAmount());
                Map<String, Object> map = Maps.newHashMap();
                map.put(ReconConstants.TRANS_LOG_LIST, transLog);
                map.put(ReconConstants.RECON_TYPE, ReconType.REPAY.name());
                map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
                map.put(ReconConstants.RECON_STATUS, ReconResultStatus.UNRECON.name());
                saveDif2DB(map, orderDate);
            });
        }
    }

    /**
     * 获得订单记录
     *
     * @param transId
     * @return
     */
    private StageOrder getStageOrder(String transId) {
        return stageOrderService.getStageOrderLoanReceiptNo(transId);
    }

    /**
     * 获得匹配的transLog记录
     *
     * @param jsonObj
     * @param stageOrder
     * @return
     */
    private Optional<TransLog> getMatchedTransLog(JSONObject jsonObj, StageOrder stageOrder) {
        List<TransLog> transLogs = getUnfilteredTransLogs(jsonObj, stageOrder);
        if (CollectionUtils.isEmpty(transLogs)) {
            return Optional.empty();
        }

        if (REPAY_MODE_SETTLEMENT_IN_ADVANCE.equals(jsonObj.getString(REPAY_MODE))) {
            return getTransLogCaseSettlementInAdvance(stageOrder, transLogs);
        } else {
            return getTransLogCaseNormal(transLogs);
        }
    }

    /**
     * 获得待筛选的transLog记录
     *
     * @param jsonObj
     * @param stageOrder
     * @return
     */
    private List<TransLog> getUnfilteredTransLogs(JSONObject jsonObj, StageOrder stageOrder) {
        List<TransLog> transLogs = transLogMapper.selectByExample(buildTransLogExample(stageOrder));
        if (CollectionUtils.isEmpty(transLogs)) {
            return Lists.newArrayList();
        }

        return transLogs.stream().filter(getTransLogPredicate(jsonObj)).collect(Collectors.toList());
    }

    /**
     * 获得transLog断言器，利用内存过滤代替SQL过滤
     *
     * @param jsonObj
     * @return
     */
    private Predicate<TransLog> getTransLogPredicate(JSONObject jsonObj) {
        return transLog ->
                TranType.REPAY.name().equals(transLog.getTransType())
                        && ReconResultStatus.UNRECON.name().equals(transLog.getReconState())
                        && (Objects.nonNull(transLog.getMerchDate()) && transLog.getMerchDate().compareTo(
                        getRepaidTime(jsonObj.getString(ReconConstants.TRANS_DATE))) >= 0);
    }

    /**
     * 获得「正常还款」及「代偿还款」时对应的transLog记录
     *
     * @param transLogs
     * @return
     */
    private Optional<TransLog> getTransLogCaseNormal(List<TransLog> transLogs) {
        Optional<TransLog> transLogOptional = transLogs.stream()
                .filter(transLog -> transLog.getBeginStage().equals(transLog.getEndStage()))
                .findAny();

        return transLogOptional;
    }

    /**
     * 获得「提前结清」时对应的transLog记录
     *
     * @param stageOrder
     * @param transLogs
     * @return
     */
    private Optional<TransLog> getTransLogCaseSettlementInAdvance(StageOrder stageOrder, List<TransLog> transLogs) {
        // 先尝试查找提前结清的那笔transLog记录
        Optional<TransLog> transLogOptional = transLogs.stream()
                .filter(transLog -> !transLog.getBeginStage().equals(transLog.getEndStage()))
                .findAny();

        return transLogOptional.map(Optional::of)
                .orElseGet(() -> {
                    // 如果没找到，则可能是「单期产品」的提前结清或「多期产品」的「最后一期」提前结清
                    return transLogs.stream()
                            .filter(f -> f.getBeginStage().equals(stageOrder.getTotalStage()))
                            .findAny();
                });
    }

    private TransLogExample buildTransLogExample(Date orderDate) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andMerchDateEqualTo(convertTime(orderDate, DATE_START_FLAG))
                .andResultEqualTo(TransResultStatus.SUCCESS.name())
                .andReconStateEqualTo(ReconResultStatus.UNRECON.name())
                .andTransTypeEqualTo(TranType.REPAY.name());
        return transLogExample;
    }

    private TransLogExample buildTransLogExample(StageOrder stageOrder) {
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo());
        return transLogExample;
    }

    /**
     * 更新订单分期记录
     *
     * @param transLog
     * @param jsonObj
     */
    private void updateStagePlan(TransLog transLog, JSONObject jsonObj) {
        List<StagePlan> stagePlanList = stagePlanMapper.selectByExample(buildStagePlanExample(transLog));
        final int realPrincipal = stagePlanList.stream().mapToInt(StagePlan::getPrincipal).sum();
        final int interest = jsonObj.getIntValue(ReconConstants.TRANS_AMT) - realPrincipal;
        Date transDate = getRepaidTime(jsonObj.getString(ReconConstants.TRANS_DATE));

        stagePlanList.forEach(item -> {
            StagePlan stagePlan = new StagePlan();
            stagePlan.setId(item.getId());
            stagePlan.setFundRepaidTime(transDate);
            stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            stagePlan.setReconState(ReconResultStatus.SUCCESS.name());

            if (transLog.getBeginStage().equals(item.getStageNo())) {
                stagePlan.setActualAmount(item.getPrincipal() + interest);
            } else {
                stagePlan.setActualAmount(item.getPrincipal());
            }

            if (REPAY_MODE_AGENT_REPAYMENT.equals(jsonObj.getString(REPAY_MODE))) {
                stagePlan.setIsMargin(Boolean.TRUE);
            }

            stagePlanService.updateByPrimaryKeySelective(stagePlan);
            updateStageOrder(item, transDate);
        });
    }

    /**
     * 更新订单记录
     *
     * @param stagePlan
     * @param repaidTime
     */
    private void updateStageOrder(StagePlan stagePlan, Date repaidTime) {
        // 如果最后一个分期也结清，则更新结清订单
        if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())
                && stagePlan.getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.name())) {
            StageOrder stageOrder = new StageOrder();
            stageOrder.setFundStatus(StageOrderStatus.PAY_OFF.name());
            stageOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateOrderByOrderNo(stageOrder, stagePlan.getStageOrderNo());
        }
    }

    private StagePlanExample buildStagePlanExample(TransLog transLog) {
        StagePlanExample stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageOrderNoEqualTo(transLog.getStageOrderNo())
                .andStageNoBetween(transLog.getBeginStage(), transLog.getEndStage())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        return stagePlanExample;
    }
}
