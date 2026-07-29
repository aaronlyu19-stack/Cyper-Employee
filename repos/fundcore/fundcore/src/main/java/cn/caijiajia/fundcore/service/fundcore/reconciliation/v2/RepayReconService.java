package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.constant.clearing.ClearingReconConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.ClearingRepayReconAgentAdapter;
import cn.caijiajia.fundcore.service.fundcore.credit.limit.CreditLimitService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
public class RepayReconService extends CommonReconService {

    @Autowired
    protected CreditLimitService creditLimitService;

    protected List<String> getRepaySubTransTypeList() {
        return null;
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(object.getString(ReconConstants.TRANS_ID));
        if (stageOrder == null) {
            return false;
        }
        TransLogExample transLogExample = getTransLogExample(object, stageOrder);
        List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs) && TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
            return true;
        } else if (CollectionUtils.isEmpty(transLogs)) {
            return true;
        } else {
            TransLog transLog = transLogs.get(0);
            if (transLogs.size() > 1) {
                log.info("订单号:{} 存在多条[trans_Log]记录", stageOrder.getStageOrderNo());
                return true;
            }
            map.put(ReconConstants.TRANS_LOG_LIST, transLog);
            reconCounts.getHbRepayCount().getAndIncrement();
            if (transLog.getAmount() != null) {
                if (!this.isSingleRepay(transLog) && TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                    reconCounts.getHbRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
                } else {
                    reconCounts.getHbRepayAmt().getAndAdd((long) transLog.getAmount());
                }
            }
            if (TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger(ReconConstants.TRANS_AMT));
                this.saveActualAmount(transLog, object.getInteger(ReconConstants.TRANS_AMT), getRepaidTime(object.getString(ReconConstants.TRANS_DATE)));
            }

            return false;
        }
    }


    @Override
    protected boolean ifAccum() {
        return false;
    }

    protected TransLogExample getTransLogExample(JSONObject object, StageOrder stageOrder) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria()
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andBeginStageEqualTo(object.getInteger(ReconConstants.STAGE))
                .andAmountGreaterThanOrEqualTo(object.getInteger(ReconConstants.TRANS_AMT))
                .andResultEqualTo(TransResultStatus.SUCCESS.toString());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(stageOrder.getFund());
        }
        return transLogExample;
    }

    protected Date getRepaidTime(String dateStr) {
        try {
            return (DateUtils.stringToDate(dateStr));
        } catch (Exception var2) {
            return null;
        }
    }

    protected void saveActualAmount(TransLog transLog, Integer actualAmount, Date repaidTime) {
        this.checkTransLogBeginStage(transLog);
        StagePlanExample stagePlanExample;
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        if (this.isSingleRepay(transLog)) {
            stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageOrderNoEqualTo(transLog.getStageOrderNo())
                    .andStageNoEqualTo(transLog.getBeginStage())
                    .andFundEqualTo(order.getFund());
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setActualAmount(actualAmount);
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repaidTime);
            updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
            this.stagePlanService.updateByExampleSelective(updateStagePlan, stagePlanExample);
            updateFundStatus(order, repaidTime, transLog.getBeginStage());
        } else {
            List<StagePlan> stagePlanList = this.stagePlanService.listByStageScopeOrdered(transLog.getStageOrderNo(),transLog.getBeginStage(),transLog.getEndStage());
            Integer restAmount = actualAmount;

            for (int i = 0; i < stagePlanList.size(); ++i) {
                StagePlan updateStagePlan;
                if (i == stagePlanList.size() - 1 || restAmount - (stagePlanList.get(i)).getPrincipal() < (stagePlanList.get(i + 1)).getPrincipal()) {
                    updateStagePlan = new StagePlan();
                    updateStagePlan.setActualAmount(restAmount);
                    updateStagePlan.setFundRepaidTime(repaidTime);
                    updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                    updateStagePlan.setId((stagePlanList.get(i)).getId());
                    this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
                    break;
                }

                restAmount = restAmount - (stagePlanList.get(i)).getPrincipal();
                updateStagePlan = new StagePlan();
                updateStagePlan.setActualAmount((stagePlanList.get(i)).getPrincipal());
                updateStagePlan.setFundRepaidTime(repaidTime);
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setReconState(ReconResultStatus.SUCCESS.name());
                updateStagePlan.setId((stagePlanList.get(i)).getId());
                this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            }

            // 上面是倒序查询，这里找到第一条就行
            updateFundStatus(order, repaidTime, (stagePlanList.get(0)).getStageNo());
        }

    }

    private void updateFundStatus(StageOrder order, Date repaidTime, Integer maxStageNo) {
        if (StagePlanStatusEnum.LENDING.name().equals(order.getFundStatus()) && maxStageNo.equals(order.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.name());
            updateOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
        }
    }

    protected void checkTransLogBeginStage(TransLog transLog) {
    }

    protected Boolean isSingleRepay(TransLog transLog) {
        if (transLog.getEndStage().equals(transLog.getBeginStage())) {
            StagePlan stagePlan = this.stagePlanService.getStagePlanByStage(transLog.getStageOrderNo(),transLog.getBeginStage());
            return !stagePlan.getStageNo().equals((stagePlan.getTotalStage()));
        } else {
            return false;
        }
    }

    @Override
    public void saveDif2DB(Map<String, Object> map, Date orderDate) {
        ReconciliationDifLog record = new ReconciliationDifLog();
        if (map.get(ReconConstants.BANK_DATA) != null) {
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            record.setInboundId(object.getString(ReconConstants.TRANS_ID));
            record.setBankOriginalData(JSONObject.toJSONString(object));
        }
        if (map.get(ReconConstants.DIF_DATA) != null) {
            record.setDifferentData(map.get(ReconConstants.DIF_DATA).toString());
        }

        TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);
        if (transLog != null) {
            record.setHbOriginalData(JSONObject.toJSONString(transLog));
            record.setHbStageOrderNo(transLog.getStageOrderNo());
        }

        record.setType(map.get(ReconConstants.RECON_DIF_TYPE) == null
                ? ""
                : map.get(ReconConstants.RECON_DIF_TYPE).toString());
        record.setTradeType(map.get(ReconConstants.RECON_TYPE) == null
                ? ""
                : map.get(ReconConstants.RECON_TYPE).toString());
        record.setOrderDate(orderDate);
        record.setReconDate(new Date());
        record.setModifiedTime(new Date());
        record.setChannel(DbKeyThreadlocalStore.getBankThreadLocal());

        this.reconciliationDifLogMapper.insert(record);
        this.updateReconStatus(map);

        ReconDiffInfoBo reconDiffInfoBo = new ReconDiffInfoBo();
        BeanUtils.copyProperties(record, reconDiffInfoBo);
        this.bankDockingProducer.sendReconDiffInfo(reconDiffInfoBo);
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        if (this.compareRepay(map)) {
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            if (TransResultStatus.SUCCESS.toString().equals(object.getString(ReconConstants.TRANS_STATUS))) {
                reconCounts.getRepaySuccessCount().getAndIncrement();

                try {
                    this.insertRepayTcCode(map, TradeTypeEnum.PROFIT);
                } catch (Exception var5) {
                    log.warn(DbKeyThreadlocalStore.getBankThreadLocal() + "插入分润tc错误", var5);
                }
            }

            return true;
        } else {
            reconCounts.getRepayDifCount().getAndIncrement();
            return false;
        }
    }

    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);
        StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        List<StagePlan> stagePlanList = this.stagePlanService.selectEarltSettlePlans(transLog.getStageOrderNo(),transLog.getBeginStage(),transLog.getEndStage());
        Iterator var8 = stagePlanList.iterator();

        while (var8.hasNext()) {
            StagePlan stagePlan = (StagePlan) var8.next();
            AccountTradeReq accountTrade = new AccountTradeReq();
            accountTrade.setHbOrderNo(stageOrder.getStageOrderNo());
            accountTrade.setHbPlanNo(stagePlan.getStagePlanNo());
            accountTrade.setFundReceiptNo(stageOrder.getLoanReceiptNo());
            accountTrade.setStage(stagePlan.getStageNo());
            accountTrade.setType(tradeTypeEnum.toString());
            accountTrade.setDirection(tradeTypeEnum.getDirection().toString());
            accountTrade.setTcCode(tradeTypeEnum.getTcCode());
            accountTrade.setAmount(stagePlan.getActualAmount());
            accountTrade.setBizSerial(transLog.getBizSerial());
            accountTrade.setTradeType(IncomeTradeType.NN.toString());
            accountTrade.setFund(DbKeyThreadlocalStore.getBankThreadLocal());
            accountTrade.setTradeAt(getRepaidTime(object.getString("transDate")));
            this.bankDockingProducer.sendProfitAccountTrade(accountTrade);
        }

    }

    protected boolean compareRepay(Map<String, Object> map) {
        TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        if (transLog != null && object != null) {
            boolean reconResult = object.getString(ReconConstants.TRANS_STATUS).equals(transLog.getResult())
                    || TransResultStatus.UNKNOWN.toString().equals(transLog.getResult());

            if (!reconResult) {
                map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
                map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.STATUS_DIF);
                map.put(ReconConstants.DIF_DATA, differentData(object, transLog));
                return false;
            } else {
                if (!TransResultStatus.FAILED.toString().equals(object.getString(ReconConstants.TRANS_STATUS))
                        && this.isSingleRepay(transLog)) {
                    reconResult = Objects.equals(object.getInteger(ReconConstants.TRANS_AMT), transLog.getAmount());
                }
                if (!reconResult) {
                    map.put(ReconConstants.RECON_STATUS, ReconResultStatus.FAIL.toString());
                    map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.AMOUNT_DIF);
                    map.put(ReconConstants.DIF_DATA, differentData(object, transLog));
                } else {
                    map.put(ReconConstants.RECON_STATUS, ReconResultStatus.SUCCESS.toString());
                }

                return reconResult;
            }
        }
        return false;
    }

    protected String differentData(JSONObject object, TransLog transLog) {
        JSONObject json = new JSONObject();
        Integer totalAmount = 0;

        if (transLog != null) {
            totalAmount = transLog.getAmount();
        }

        if (totalAmount == null) {
            json.put("hbAmount", totalAmount);
            json.put("bankAmount", object.getInteger(ReconConstants.TRANS_AMT));
        }

        if (totalAmount != null && object.getInteger(ReconConstants.TRANS_AMT).equals(totalAmount)) {
            json.put("hbAmount", totalAmount);
            json.put("bankAmount", object.getInteger(ReconConstants.TRANS_AMT));
        }

        if (!object.getString(ReconConstants.TRANS_STATUS).equals(transLog.getResult())) {
            json.put("hbStatus", transLog.getResult());
            json.put("bankStatus", object.getString(ReconConstants.TRANS_STATUS));
            return json.toJSONString();
        } else {
            return json.toJSONString();
        }
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        TransLog transLog = (TransLog) map.get(ReconConstants.TRANS_LOG_LIST);
        JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
        if (transLog != null) {
            TransLog newTransLog = new TransLog();
            newTransLog.setTransSerial(transLog.getTransSerial());
            newTransLog.setReconState(map.get(ReconConstants.RECON_STATUS).toString());
            if (TransResultStatus.UNKNOWN.toString().equals(transLog.getResult())) {
                newTransLog.setResult(object.getString(ReconConstants.TRANS_STATUS));
            }

            this.transLogService.updateByPrimaryKeySelective(newTransLog);
        }

    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        TransLogExample transLogExample = getBankDropQueryCondition(reconCounts, orderDate);
        List<TransLog> transLogList = this.transLogMapper.selectByExample(transLogExample);
        if (!CollectionUtils.isEmpty(transLogList)) {
//            Set<String> set = Sets.newHashSet();
            Iterator var10 = transLogList.iterator();

            while (var10.hasNext()) {

                TransLog transLog = (TransLog) var10.next();
//                set.add(transLog.getTransSerial());

                reconCounts.getHbRepayCount().getAndIncrement();
                reconCounts.getHbRepayAmt().getAndAdd(transLog.getAmount());
                reconCounts.getBankRepaySingleOutCount().getAndIncrement();
                Map<String, Object> map = Maps.newHashMap();
                map.put(ReconConstants.TRANS_LOG_LIST, transLog);
                map.put(ReconConstants.RECON_TYPE, ReconType.REPAY.toString());
                map.put(ReconConstants.RECON_STATUS, ReconResultStatus.UNRECON.toString());
                map.put(ReconConstants.RECON_DIF_TYPE, ReconDifType.BANK_SINGLE_OUT);
                this.saveDif2DB(map, orderDate);
            }
        }
    }

    protected TransLogExample getBankDropQueryCondition(ReconCounts reconCounts, Date orderDate) {
        new SimpleDateFormat("yyyy-MM-dd");
        Date start = this.convertTime(orderDate, "start");

        this.convertTime(orderDate, "end");
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria();
        criteria.andMerchDateEqualTo(start).
                andResultEqualTo(TransResultStatus.SUCCESS.toString()).
                andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        List<String> repaySubTransTypeList = this.getRepaySubTransTypeList();

        if (!CollectionUtils.isEmpty(repaySubTransTypeList)) {
            criteria.andSubTransTypeIn(repaySubTransTypeList);
        }
        return transLogExample;
    }

    @Override
    public void summaryRecon(ReconCounts reconCounts, Date orderDate) {
        ReconciliationSummary reconSummary = new ReconciliationSummary();
        reconSummary.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        reconSummary.setSummaryDate(new Date());
        reconSummary.setType(ReconType.REPAY.toString());
        reconSummary.setStatus(RecSummaryStatus.DONE.toString());
        reconSummary.setSummaryOrderDate(orderDate);
        reconSummary.setOrderSumCountHb(reconCounts.getHbRepayCount().get());
        reconSummary.setOrderSumCountBank(reconCounts.getBankRepayCount().get());
        reconSummary.setAmountBank(reconCounts.getBankRepayAmt().get());
        reconSummary.setAmountHb(reconCounts.getHbRepayAmt().get());
        reconSummary.setSingleOutCountHb(reconCounts.getHbRepaySingleOutCount().get());
        reconSummary.setSingleOutCountBank(reconCounts.getBankRepaySingleOutCount().get());
        reconSummary.setDifferentCount(reconCounts.getRepayDifCount().get());
        reconSummary.setSuccessCount(reconCounts.getRepaySuccessCount().get());
        this.reconciliationSummaryMapper.insertSelective(reconSummary);
        ReconResultBo reconResultBo = new ReconResultBo();
        BeanUtils.copyProperties(reconSummary, reconResultBo);
        this.bankDockingProducer.sendReconResult(reconResultBo);
    }
//
//    public TransLog getTransLogByRepayReconInfo(JSONObject object) {
//        List<TransLog> transLogs = new ArrayList<>();
//        TransLogExample transLogExample;
//        if (object.containsKey("repayNo")) {
//            transLogExample = new TransLogExample();
//            TransLogExample.Criteria criteria = transLogExample.createCriteria().andSerialNoEqualTo(object.getString("repayNo"));
//            if (transLogService.getCommonSwitch()) {
//                criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
//            }
//            transLogs = this.transLogMapper.selectByExample(transLogExample);
//        }
//        if (CollectionUtils.isEmpty(transLogs) && TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
//            if (!object.containsKey(ReconConstants.TRANS_ID)) {
//                return null;
//            }
//            StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(object.getString(ReconConstants.TRANS_ID));
//            if (stageOrder == null) {
//                stageOrder = stageOrderService.getStageOrderByStageOrderNo(object.getString(ReconConstants.STAGE_ORDER));
//            }
//            if (stageOrder == null) {
//                return null;
//            }
//            transLogExample = new TransLogExample();
//            TransLogExample.Criteria criteria = transLogExample.createCriteria();
//            if (transLogService.getCommonSwitch()) {
//                criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
//            }
//            if (object.containsKey("stage")) {
//                criteria.andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andTransTypeEqualTo(ReconType.REPAY.toString()).andBeginStageEqualTo(object.getInteger("stage"));
//            } else {
//                criteria.andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andTransTypeEqualTo(ReconType.REPAY.toString()).andEndStageEqualTo(stageOrder.getTotalStage()).andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
//            }
//            transLogs = this.transLogMapper.selectByExample(transLogExample);
//        }
//
//        if (CollectionUtils.isEmpty(transLogs)) {
//            return null;
//        }
//        return transLogs.get(0);
//    }

    @Override
    protected void droppedAfter(Map<String, Object> map, ReconCounts reconCounts) {
        try {
            if(!ifClearing()) {
                return;
            }
            JSONObject object = (JSONObject) map.get(ReconConstants.BANK_DATA);
            object.put(ClearingReconConstant.ACTUAL_LABEL, Optional.ofNullable(object.get(ClearingReconConstant.ACTUAL_LABEL)).orElse(map.get(ClearingReconConstant.ACTUAL_LABEL)));
            clearingRepayReconAgentAdapter.handle(object, ClearingRepayReconOperationContext.builder().ifAccum(ifAccum()).build());
        } catch (Exception e) {
            log.warn("二清对账处理异常：", e);
        }

    }

    @Override
    protected BankEnum getBank() {
        return null;
    }
}
