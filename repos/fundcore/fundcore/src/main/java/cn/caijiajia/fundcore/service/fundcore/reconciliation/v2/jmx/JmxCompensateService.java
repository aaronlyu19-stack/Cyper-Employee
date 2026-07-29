package cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.jmx;

import cn.caijiajia.bankgateway.common.bo.ReconCounts;
import cn.caijiajia.bankgateway.common.bo.ReconDiffInfoBo;
import cn.caijiajia.bankgateway.common.bo.ReconResultBo;
import cn.caijiajia.bankgateway.common.constant.*;
import cn.caijiajia.bankgateway.common.req.AccountTradeReq;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.CommonReconService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.IncomeTradeType;
import cn.caijiajia.loanutil.enums.TradeTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @author zhanghua
 */
@Slf4j
@Service
public class JmxCompensateService extends CommonReconService {

    protected List<String> getRepaySubTransTypeList() {
        return null;
    }

    @Override
    public boolean isHbDropped(Map<String, Object> map, ReconCounts reconCounts) {
        JSONObject object = (JSONObject) map.get("bankData");
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(object.getString("transId"));
        if (stageOrder == null) {
            return false;
        }
        TransLogExample transLogExample = new TransLogExample();
        transLogExample.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andBeginStageEqualTo(object.getInteger("stage"));
        List<TransLog> transLogs = this.transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isEmpty(transLogs) && TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
            reconCounts.getBankRepayCount().getAndIncrement();
            map.put("reconDifType", ReconDifType.HB_SINGLE_OUT.toString());
            reconCounts.getHbRepaySingleOutCount().getAndIncrement();
            reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
            return true;
        } else if (CollectionUtils.isEmpty(transLogs)) {
            return true;
        } else {
            TransLog transLog = transLogs.get(0);
            if (transLogs.size() > 1) {
                log.info("订单号{}trans_Log存在多条记录", stageOrder.getStageOrderNo());
                return true;
            }
            map.put("transLogList", transLog);
            reconCounts.getHbRepayCount().getAndIncrement();
            if (transLog.getAmount() != null) {
                if (!this.isSingleRepay(transLog) && TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                    reconCounts.getHbRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                } else {
                    reconCounts.getHbRepayAmt().getAndAdd((long) transLog.getAmount());
                }
            }

            if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                reconCounts.getBankRepayCount().getAndIncrement();
                reconCounts.getBankRepayAmt().getAndAdd((long) object.getInteger("transAmt"));
                this.saveActualAmount(transLog, object.getInteger("transAmt"), getRepaidTime(object.getString("transDate")));
            }

            return false;
        }
    }


//    private static TransLog getTransLog(List<TransLog> transLogs) {
//        TransLog transLog = null;
//        for (TransLog transLog1 : transLogs) {
//            if (("SUCCESS").equals(transLog1.getResult().trim())) {
//                transLog = transLog1;
//            }
//        }
//        if (transLog == null && transLogs != null) {
//            transLog = transLogs.get(0);
//        }
//        return transLog;
//    }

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
        if (this.isSingleRepay(transLog)) {
            StagePlan updateStagePlan = new StagePlan();
            updateStagePlan.setActualAmount(actualAmount);
            updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateStagePlan.setFundRepaidTime(repaidTime);
            stagePlanService.updatePlanByOrderNoAndStageNo(updateStagePlan, transLog.getStageOrderNo(), transLog.getBeginStage());

        } else {
            stagePlanExample = new StagePlanExample();
            stagePlanExample.createCriteria().andStageNoBetween(transLog.getBeginStage(), transLog.getEndStage()).andStageOrderNoEqualTo(transLog.getStageOrderNo())
                    .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            stagePlanExample.setOrderByClause("stage_no desc");
            List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(stagePlanExample);
            Integer restAmount = actualAmount;

            for (int i = 0; i < stagePlanList.size(); ++i) {
                StagePlan updateStagePlan;
                if (i == stagePlanList.size() - 1 || restAmount - ((StagePlan) stagePlanList.get(i)).getPrincipal() < ((StagePlan) stagePlanList.get(i + 1)).getPrincipal()) {
                    updateStagePlan = new StagePlan();
                    updateStagePlan.setActualAmount(restAmount);
                    updateStagePlan.setFundRepaidTime(repaidTime);
                    updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                    updateStagePlan.setId(((StagePlan) stagePlanList.get(i)).getId());
                    this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
                    break;
                }
                restAmount = restAmount - ((StagePlan) stagePlanList.get(i)).getPrincipal();
                updateStagePlan = new StagePlan();
                updateStagePlan.setActualAmount(((StagePlan) stagePlanList.get(i)).getPrincipal());
                updateStagePlan.setFundRepaidTime(repaidTime);
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setId(((StagePlan) stagePlanList.get(i)).getId());
                this.stagePlanService.updateByPrimaryKeySelective(updateStagePlan);
            }
        }
        stagePlanExample = new StagePlanExample();
        stagePlanExample.createCriteria().andStageNoBetween(transLog.getBeginStage(), transLog.getEndStage())
                .andStageOrderNoEqualTo(transLog.getStageOrderNo())
                .andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        stagePlanExample.setOrderByClause("stage_no desc");
        List<StagePlan> stagePlanList = this.stagePlanMapper.selectByExample(stagePlanExample);
        if (stagePlanList.size() > 0 && stagePlanList.get(0).getStageNo().equals(stagePlanList.get(0).getTotalStage())
                && stagePlanList.get(0).getHbStatus().equals(StagePlanStatusEnum.PAY_OFF.toString())) {
            StageOrder updateStageOrder = new StageOrder();
            updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
            updateStageOrder.setFundRepayTime(repaidTime);
            stageOrderService.updateOrderByOrderNo(updateStageOrder, stagePlanList.get(0).getStageOrderNo());
        }

    }

    protected void checkTransLogBeginStage(TransLog transLog) {
    }

    protected Boolean isSingleRepay(TransLog transLog) {
        if (transLog.getEndStage().equals(transLog.getBeginStage())) {
            StagePlan plan = stagePlanService.getStagePlanByStage(transLog.getStageOrderNo(), transLog.getBeginStage());
            return !(plan).getStageNo().equals((plan).getTotalStage());
        } else {
            return false;
        }
    }

    @Override
    public void saveDif2DB(Map<String, Object> map, Date orderDate) {
        ReconciliationDifLog record = new ReconciliationDifLog();
        if (map.get("bankData") != null) {
            JSONObject object = (JSONObject) map.get("bankData");
            record.setInboundId(object.getString("transId"));
            record.setBankOriginalData(JSONObject.toJSONString(object));
        }

        if (map.get("difData") != null) {
            record.setDifferentData(map.get("difData") == null ? "" : map.get("difData").toString());
        }

        StringBuilder sb = new StringBuilder();
        TransLog transLog = (TransLog) map.get("transLogList");
        if (transLog != null) {
            sb.append(transLog.getStageOrderNo());
            record.setHbOriginalData(JSONObject.toJSONString(transLog));
            record.setHbStageOrderNo(sb.toString());
        }
        record.setType(map.get("reconDifType") == null ? "" : map.get("reconDifType").toString());
        record.setTradeType(map.get("reconType") == null ? "" : map.get("reconType").toString());
        record.setReconDate(new Date());
        record.setOrderDate(orderDate);
        record.setModifiedTime(new Date());
        record.setChannel(getBank().toString());
        this.reconciliationDifLogMapper.insert(record);
        this.updateReconStatus(map);
        ReconDiffInfoBo reconDiffInfoBo = new ReconDiffInfoBo();
        BeanUtils.copyProperties(record, reconDiffInfoBo);
        this.bankDockingProducer.sendReconDiffInfo(reconDiffInfoBo);
    }

    @Override
    public boolean compare(Map<String, Object> map, ReconCounts reconCounts) {
        if (this.compareRepay(map)) {
            JSONObject object = (JSONObject) map.get("bankData");
            if (TransResultStatus.SUCCESS.toString().equals(object.getString("transStatus"))) {
                reconCounts.getRepaySuccessCount().getAndIncrement();

                try {
                    this.insertRepayTcCode(map, TradeTypeEnum.PROFIT);
                } catch (Exception var5) {
                    log.warn(getBank().getBankName() + "插入分润tc错误", var5);
                }
            }

            return true;
        } else {
            reconCounts.getRepayDifCount().getAndIncrement();
            return false;
        }
    }

    protected void insertRepayTcCode(Map<String, Object> map, TradeTypeEnum tradeTypeEnum) {
        JSONObject object = (JSONObject) map.get("bankData");
        TransLog transLog = (TransLog) map.get("transLogList");
        StageOrder stageOrder = this.stageOrderService.getStageOrderByStageOrderNo(transLog.getStageOrderNo());
        List<StagePlan> stagePlanList = stagePlanService.getStagePlansBetween(transLog.getStageOrderNo(), transLog.getBeginStage(), transLog.getEndStage());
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
            accountTrade.setFund(getBank().toString());
            accountTrade.setTradeAt(getRepaidTime(object.getString("transDate")));
            this.bankDockingProducer.sendProfitAccountTrade(accountTrade);
        }

    }

    protected boolean compareRepay(Map<String, Object> map) {
        TransLog transLog = (TransLog) map.get("transLogList");
        JSONObject object = (JSONObject) map.get("bankData");
        boolean reconResult = true;
        reconResult = object.getString("transStatus").equals(transLog.getResult()) || TransResultStatus.UNKNOWN.toString().equals(transLog.getResult());
        if (!reconResult) {
            map.put("reconStatus", ReconResultStatus.FAIL.toString());
            map.put("reconDifType", ReconDifType.STATUS_DIF);
            map.put("difData", differentData(object, transLog));
            return false;
        } else {
            if (!TransResultStatus.FAILED.toString().equals(object.getString("transStatus")) && this.isSingleRepay(transLog)) {
                reconResult = Objects.equals(object.getInteger("transAmt"), transLog.getAmount());
            }

            if (reconResult) {
                map.put("reconStatus", ReconResultStatus.SUCCESS.toString());
            } else {
                map.put("reconStatus", ReconResultStatus.FAIL.toString());
                map.put("reconDifType", ReconDifType.AMOUNT_DIF);
                map.put("difData", differentData(object, transLog));
            }

            return reconResult;
        }
    }

    private static String differentData(JSONObject object, TransLog transLog) {
        JSONObject json = new JSONObject();
        Integer totalAmount = 0;
        if (transLog != null) {
            totalAmount = transLog.getAmount();
        }

        if (totalAmount == null) {
            json.put("hbAmount", totalAmount);
            json.put("bankAmount", object.getInteger("transAmt"));
        }

        if (totalAmount != null && object.getInteger("transAmt").equals(totalAmount)) {
            json.put("hbAmount", totalAmount);
            json.put("bankAmount", object.getInteger("transAmt"));
        }

        if (!object.getString("transStatus").equals(transLog.getResult())) {
            json.put("hbStatus", transLog.getResult());
            json.put("bankStatus", object.getString("transStatus"));
            return json.toJSONString();
        } else {
            return json.toJSONString();
        }
    }

    @Override
    public void updateReconStatus(Map<String, Object> map) {
        TransLog transLog = (TransLog) map.get("transLogList");
        JSONObject object = (JSONObject) map.get("bankData");
        if (transLog != null) {
            TransLog newTransLog = new TransLog();
            newTransLog.setTransSerial(transLog.getTransSerial());
            newTransLog.setReconState(map.get("reconStatus").toString());
            if (TransResultStatus.UNKNOWN.toString().equals(transLog.getResult())) {
                newTransLog.setResult(object.getString("transStatus"));
            }

            this.transLogService.updateByPrimaryKeySelective(newTransLog);
        }

    }

    @Override
    public void bankDropped(ReconCounts reconCounts, Date orderDate) {
        new SimpleDateFormat("yyyy-MM-dd");
        Date start = this.convertTime(orderDate, "start");
        this.convertTime(orderDate, "end");
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria();
        criteria.andMerchDateEqualTo(start).
                andResultEqualTo(TransResultStatus.SUCCESS.toString()).
                andReconStateEqualTo(ReconResultStatus.UNRECON.toString());
        List<String> repaySubTransTypeList = this.getRepaySubTransTypeList();
        if (!CollectionUtils.isEmpty(repaySubTransTypeList)) {
            criteria.andTransTypeIn(repaySubTransTypeList);
        }
        List<TransLog> transLogList = this.transLogMapper.selectByExample(transLogExample);
        if (!CollectionUtils.isEmpty(transLogList)) {
            Set<String> set = Sets.newHashSet();
            Iterator var10 = transLogList.iterator();

            while (var10.hasNext()) {

                TransLog transLog = (TransLog) var10.next();
                set.add(transLog.getTransSerial());

                reconCounts.getHbRepayCount().getAndIncrement();
                reconCounts.getHbRepayAmt().getAndAdd(transLog.getAmount());
                reconCounts.getBankRepaySingleOutCount().getAndIncrement();
                Map<String, Object> map = Maps.newHashMap();
                map.put("transLogList", transLog);
                map.put("reconType", ReconType.REPAY.toString());
                map.put("reconStatus", ReconResultStatus.UNRECON.toString());
                map.put("reconDifType", ReconDifType.BANK_SINGLE_OUT);
                this.saveDif2DB(map, orderDate);
            }
        }

    }

    @Override
    public void summaryRecon(ReconCounts reconCounts, Date orderDate) {
        ReconciliationSummary reconSummary = new ReconciliationSummary();
        reconSummary.setBank(getBank().toString());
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

    @Override
    protected BankEnum getBank() {
        return BankEnum.JMX;
    }

    @Override
    public String findReconFile(String dateStr, String type) {
        return super.findReconFile(dateStr, type);
    }
}
